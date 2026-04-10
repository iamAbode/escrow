package com.rapidbite.escrow.service.impl;

import com.rapidbite.escrow.dto.request.CreateOrderRequest;
import com.rapidbite.escrow.dto.response.CreateOrderResponse;
import com.rapidbite.escrow.dto.response.OrderTimelineResponse;
import com.rapidbite.escrow.dto.response.TimelineEventResponse;
import com.rapidbite.escrow.entity.AuditLog;
import com.rapidbite.escrow.entity.Dispute;
import com.rapidbite.escrow.entity.EscrowOrder;
import com.rapidbite.escrow.entity.EscrowTransaction;
import com.rapidbite.escrow.entity.Refund;
import com.rapidbite.escrow.entity.User;
import com.rapidbite.escrow.exception.ResourceNotFoundException;
import com.rapidbite.escrow.repository.DisputeRepository;
import com.rapidbite.escrow.repository.EscrowOrderRepository;
import com.rapidbite.escrow.repository.RefundRepository;
import com.rapidbite.escrow.repository.UserRepository;
import com.rapidbite.escrow.service.AuditLogService;
import com.rapidbite.escrow.service.EscrowOrderService;
import com.rapidbite.escrow.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EscrowOrderServiceImpl implements EscrowOrderService {

    private final EscrowOrderRepository escrowOrderRepository;
    private final UserRepository userRepository;
    private final TransactionService transactionService;
    private final AuditLogService auditLogService;
    private final DisputeRepository disputeRepository;
    private final RefundRepository refundRepository;

    @Override
    @Transactional
    public CreateOrderResponse createOrder(CreateOrderRequest request) {
        log.info("event=create_order buyerId={} sellerId={}", request.getBuyerId(), request.getSellerId());
        User buyer = userRepository.findById(request.getBuyerId())
                .orElseThrow(() -> new ResourceNotFoundException("Buyer not found: " + request.getBuyerId()));

        User seller = userRepository.findById(request.getSellerId())
                .orElseThrow(() -> new ResourceNotFoundException("Seller not found: " + request.getSellerId()));

        EscrowOrder order = new EscrowOrder();
        order.setBuyer(buyer);
        order.setSeller(seller);
        order.setItemName(request.getItemName());
        order.setItemDescription(request.getItemDescription());
        order.setAmount(request.getAmount());

        EscrowOrder saved = escrowOrderRepository.save(order);
        auditLogService.record(saved, "ORDER_CREATED", "Escrow order created");
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CreateOrderResponse getOrder(UUID orderId) {
        EscrowOrder order = findOrder(orderId);
        return toResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderTimelineResponse getTimeline(UUID orderId) {
        findOrder(orderId);

        List<TimelineEventResponse> events = new ArrayList<>();

        List<AuditLog> logs = auditLogService.findAllByOrderId(orderId);
        for (AuditLog log : logs) {
            events.add(TimelineEventResponse.builder()
                    .timestamp(log.getCreatedAt())
                    .type("AUDIT")
                    .action(log.getAction())
                    .details(log.getDetails())
                    .build());
        }

        List<EscrowTransaction> transactions = transactionService.findAllByOrderId(orderId);
        for (EscrowTransaction tx : transactions) {
            events.add(TimelineEventResponse.builder()
                    .timestamp(tx.getCreatedAt())
                    .type("TRANSACTION")
                    .action(tx.getType().name())
                    .details("status=" + tx.getStatus() + ", amount=" + tx.getAmount())
                    .build());
        }

        List<Dispute> disputes = disputeRepository.findAllByOrderIdOrderByCreatedAtAsc(orderId);
        for (Dispute dispute : disputes) {
            events.add(TimelineEventResponse.builder()
                    .timestamp(dispute.getCreatedAt())
                    .type("DISPUTE")
                    .action(dispute.getStatus().name())
                    .details(dispute.getReason())
                    .build());
        }

        List<Refund> refunds = refundRepository.findAllByOrderIdOrderByCreatedAtAsc(orderId);
        for (Refund refund : refunds) {
            events.add(TimelineEventResponse.builder()
                    .timestamp(refund.getCreatedAt())
                    .type("REFUND")
                    .action(refund.getStatus().name())
                    .details("amount=" + refund.getAmount() + ", reason=" + refund.getReason())
                    .build());
        }

        events.sort(Comparator.comparing(TimelineEventResponse::getTimestamp));

        return OrderTimelineResponse.builder()
                .orderId(orderId)
                .events(events)
                .build();
    }

    private EscrowOrder findOrder(UUID orderId) {
        return escrowOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }

    private CreateOrderResponse toResponse(EscrowOrder order) {
        return CreateOrderResponse.builder()
                .orderId(order.getId())
                .buyerId(order.getBuyer().getId())
                .sellerId(order.getSeller().getId())
                .itemName(order.getItemName())
                .itemDescription(order.getItemDescription())
                .amount(order.getAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
