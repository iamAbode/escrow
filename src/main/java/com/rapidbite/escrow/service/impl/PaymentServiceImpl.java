package com.rapidbite.escrow.service.impl;

import com.rapidbite.escrow.dto.request.FundEscrowRequest;
import com.rapidbite.escrow.dto.response.GeneratePaymentLinkResponse;
import com.rapidbite.escrow.entity.EscrowOrder;
import com.rapidbite.escrow.entity.PaymentLink;
import com.rapidbite.escrow.enums.OrderStatus;
import com.rapidbite.escrow.enums.TransactionStatus;
import com.rapidbite.escrow.enums.TransactionType;
import com.rapidbite.escrow.exception.BusinessLogicException;
import com.rapidbite.escrow.exception.InvalidStateException;
import com.rapidbite.escrow.exception.ResourceNotFoundException;
import com.rapidbite.escrow.repository.EscrowOrderRepository;
import com.rapidbite.escrow.repository.PaymentLinkRepository;
import com.rapidbite.escrow.service.AuditLogService;
import com.rapidbite.escrow.service.PaymentService;
import com.rapidbite.escrow.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final EscrowOrderRepository escrowOrderRepository;
    private final PaymentLinkRepository paymentLinkRepository;
    private final TransactionService transactionService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public GeneratePaymentLinkResponse generatePaymentLink(UUID orderId) {
        log.info("event=generate_payment_link orderId={}", orderId);
        EscrowOrder order = findOrder(orderId);
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new InvalidStateException("Payment link can only be generated when order is in CREATED state");
        }

        PaymentLink link = new PaymentLink();
        link.setOrder(order);
        link.setUrl("https://pay.escrow.local/checkout/" + UUID.randomUUID());
        link.setExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES));
        link.setActive(true);
        PaymentLink saved = paymentLinkRepository.save(link);

        order.setStatus(OrderStatus.PAYMENT_LINK_GENERATED);
        escrowOrderRepository.save(order);

        auditLogService.record(order, "PAYMENT_LINK_GENERATED", "Payment link generated: " + saved.getUrl());

        return GeneratePaymentLinkResponse.builder()
                .orderId(order.getId())
                .paymentLinkId(saved.getId())
                .paymentUrl(saved.getUrl())
                .expiresAt(saved.getExpiresAt())
                .active(saved.getActive())
                .build();
    }

    @Override
    @Transactional
    public void fundEscrow(UUID orderId, FundEscrowRequest request) {
        log.info("event=fund_escrow orderId={} reference={}", orderId, request.getExternalReference());
        EscrowOrder order = findOrder(orderId);

        if (order.getStatus() != OrderStatus.PAYMENT_LINK_GENERATED) {
            throw new InvalidStateException("Escrow can only be funded when payment link is generated");
        }

        if (transactionService.hasSuccessful(orderId, TransactionType.FUNDING)) {
            throw new BusinessLogicException("Order is already funded. Duplicate funding is not allowed");
        }

        PaymentLink link = paymentLinkRepository.findTopByOrderIdOrderByCreatedAtDesc(orderId)
                .orElseThrow(() -> new BusinessLogicException("Payment link does not exist for order: " + orderId));

        if (!Boolean.TRUE.equals(link.getActive()) || link.getExpiresAt().isBefore(Instant.now())) {
            throw new BusinessLogicException("Payment link is inactive or expired");
        }

        transactionService.record(
                order,
                TransactionType.FUNDING,
                TransactionStatus.SUCCESS,
                order.getAmount(),
                request.getExternalReference()
        );

        link.setActive(false);
        paymentLinkRepository.save(link);

        order.setStatus(OrderStatus.FUNDED);
        escrowOrderRepository.save(order);

        auditLogService.record(order, "ESCROW_FUNDED", "Escrow funded with reference " + request.getExternalReference());
    }

    private EscrowOrder findOrder(UUID orderId) {
        return escrowOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }
}
