package com.rapidbite.escrow.service.impl;

import com.rapidbite.escrow.dto.request.RefundRequest;
import com.rapidbite.escrow.entity.EscrowOrder;
import com.rapidbite.escrow.entity.Refund;
import com.rapidbite.escrow.enums.OrderStatus;
import com.rapidbite.escrow.enums.RefundStatus;
import com.rapidbite.escrow.enums.TransactionStatus;
import com.rapidbite.escrow.enums.TransactionType;
import com.rapidbite.escrow.exception.InvalidStateException;
import com.rapidbite.escrow.exception.ResourceNotFoundException;
import com.rapidbite.escrow.repository.EscrowOrderRepository;
import com.rapidbite.escrow.repository.RefundRepository;
import com.rapidbite.escrow.service.AuditLogService;
import com.rapidbite.escrow.service.RefundService;
import com.rapidbite.escrow.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefundServiceImpl implements RefundService {

    private final EscrowOrderRepository escrowOrderRepository;
    private final RefundRepository refundRepository;
    private final TransactionService transactionService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public UUID refund(UUID orderId, RefundRequest request) {
        log.info("event=refund orderId={} amount={} adminOverride={}", orderId, request.getAmount(), request.isAdminOverride());
        EscrowOrder order = escrowOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if (order.getStatus() == OrderStatus.FUNDS_RELEASED && !request.isAdminOverride()) {
            throw new InvalidStateException("Cannot refund after funds are released unless admin override is enabled");
        }

        boolean statusAllowsRefund = order.getStatus() == OrderStatus.FUNDED
                || order.getStatus() == OrderStatus.SHIPPED
                || order.getStatus() == OrderStatus.DELIVERED
                || order.getStatus() == OrderStatus.DISPUTED
                || (order.getStatus() == OrderStatus.FUNDS_RELEASED && request.isAdminOverride());

        if (!statusAllowsRefund) {
            throw new InvalidStateException("Refund is not allowed in current order status: " + order.getStatus());
        }

        Refund refund = new Refund();
        refund.setOrder(order);
        refund.setAmount(request.getAmount());
        refund.setReason(request.getReason());
        refund.setStatus(RefundStatus.PROCESSED);
        Refund saved = refundRepository.save(refund);

        transactionService.record(
                order,
                TransactionType.REFUND,
                TransactionStatus.SUCCESS,
                request.getAmount(),
                request.getExternalReference()
        );

        order.setStatus(OrderStatus.REFUNDED);
        escrowOrderRepository.save(order);

        auditLogService.record(order, "REFUND_PROCESSED", "Refund amount=" + request.getAmount() + ", reason=" + request.getReason());

        return saved.getId();
    }
}
