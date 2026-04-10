package com.rapidbite.escrow.service.impl;

import com.rapidbite.escrow.dto.request.RaiseDisputeRequest;
import com.rapidbite.escrow.dto.request.ResolveDisputeRequest;
import com.rapidbite.escrow.entity.Dispute;
import com.rapidbite.escrow.entity.EscrowOrder;
import com.rapidbite.escrow.enums.DisputeStatus;
import com.rapidbite.escrow.enums.OrderStatus;
import com.rapidbite.escrow.exception.InvalidStateException;
import com.rapidbite.escrow.exception.ResourceNotFoundException;
import com.rapidbite.escrow.repository.DisputeRepository;
import com.rapidbite.escrow.repository.EscrowOrderRepository;
import com.rapidbite.escrow.service.AuditLogService;
import com.rapidbite.escrow.service.DisputeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DisputeServiceImpl implements DisputeService {

    private final EscrowOrderRepository escrowOrderRepository;
    private final DisputeRepository disputeRepository;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public UUID raiseDispute(UUID orderId, RaiseDisputeRequest request) {
        log.info("event=raise_dispute orderId={}", orderId);
        EscrowOrder order = escrowOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if (!(order.getStatus() == OrderStatus.FUNDED || order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.DELIVERED)) {
            throw new InvalidStateException("Dispute can only be raised after funding and before funds release");
        }

        boolean activeDisputeExists = disputeRepository.existsByOrderIdAndStatusIn(orderId, List.of(DisputeStatus.OPEN, DisputeStatus.UNDER_REVIEW));
        if (activeDisputeExists) {
            throw new InvalidStateException("An active dispute already exists for this order");
        }

        Dispute dispute = new Dispute();
        dispute.setOrder(order);
        dispute.setReason(request.getReason());
        dispute.setStatus(DisputeStatus.OPEN);
        Dispute saved = disputeRepository.save(dispute);

        order.setStatus(OrderStatus.DISPUTED);
        escrowOrderRepository.save(order);

        auditLogService.record(order, "DISPUTE_RAISED", request.getReason());
        return saved.getId();
    }

    @Override
    @Transactional
    public void resolveDispute(UUID disputeId, ResolveDisputeRequest request) {
        log.info("event=resolve_dispute disputeId={} releaseToSeller={}", disputeId, request.getReleaseToSeller());
        Dispute dispute = disputeRepository.findById(disputeId)
                .orElseThrow(() -> new ResourceNotFoundException("Dispute not found: " + disputeId));

        if (!(dispute.getStatus() == DisputeStatus.OPEN || dispute.getStatus() == DisputeStatus.UNDER_REVIEW)) {
            throw new InvalidStateException("Only active disputes can be resolved");
        }

        EscrowOrder order = dispute.getOrder();

        if (Boolean.TRUE.equals(request.getReleaseToSeller())) {
            dispute.setStatus(DisputeStatus.RESOLVED_SELLER);
            order.setStatus(OrderStatus.DELIVERED);
        } else {
            dispute.setStatus(DisputeStatus.RESOLVED_BUYER);
            order.setStatus(OrderStatus.DISPUTED);
        }

        disputeRepository.save(dispute);
        escrowOrderRepository.save(order);

        auditLogService.record(order,
                "DISPUTE_RESOLVED",
                "releaseToSeller=" + request.getReleaseToSeller() + ", note=" + request.getResolutionNote());
    }
}
