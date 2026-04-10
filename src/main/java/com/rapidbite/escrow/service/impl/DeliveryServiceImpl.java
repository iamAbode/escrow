package com.rapidbite.escrow.service.impl;

import com.rapidbite.escrow.dto.request.ConfirmDeliveryRequest;
import com.rapidbite.escrow.dto.request.ReleaseFundsRequest;
import com.rapidbite.escrow.entity.DeliveryConfirmation;
import com.rapidbite.escrow.entity.Dispute;
import com.rapidbite.escrow.entity.EscrowOrder;
import com.rapidbite.escrow.entity.Shipment;
import com.rapidbite.escrow.enums.DisputeStatus;
import com.rapidbite.escrow.enums.OrderStatus;
import com.rapidbite.escrow.enums.TransactionStatus;
import com.rapidbite.escrow.enums.TransactionType;
import com.rapidbite.escrow.exception.BusinessLogicException;
import com.rapidbite.escrow.exception.InvalidStateException;
import com.rapidbite.escrow.exception.ResourceNotFoundException;
import com.rapidbite.escrow.repository.DeliveryConfirmationRepository;
import com.rapidbite.escrow.repository.DisputeRepository;
import com.rapidbite.escrow.repository.EscrowOrderRepository;
import com.rapidbite.escrow.repository.ShipmentRepository;
import com.rapidbite.escrow.service.AuditLogService;
import com.rapidbite.escrow.service.DeliveryService;
import com.rapidbite.escrow.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryServiceImpl implements DeliveryService {

    private final EscrowOrderRepository escrowOrderRepository;
    private final ShipmentRepository shipmentRepository;
    private final DeliveryConfirmationRepository deliveryConfirmationRepository;
    private final DisputeRepository disputeRepository;
    private final TransactionService transactionService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public void confirmDelivery(UUID orderId, ConfirmDeliveryRequest request) {
        log.info("event=confirm_delivery orderId={} buyerConfirmed={}", orderId, request.getBuyerConfirmed());
        EscrowOrder order = findOrder(orderId);

        if (order.getStatus() != OrderStatus.SHIPPED) {
            throw new InvalidStateException("Cannot confirm delivery before order is shipped");
        }

        Shipment shipment = shipmentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new BusinessLogicException("Shipment not found for order: " + orderId));

        if (deliveryConfirmationRepository.existsByShipmentId(shipment.getId())) {
            throw new InvalidStateException("Delivery is already confirmed for this shipment");
        }

        DeliveryConfirmation confirmation = new DeliveryConfirmation();
        confirmation.setShipment(shipment);
        confirmation.setConfirmedAt(Instant.now());
        confirmation.setBuyerConfirmed(request.getBuyerConfirmed());
        deliveryConfirmationRepository.save(confirmation);

        order.setStatus(OrderStatus.DELIVERED);
        escrowOrderRepository.save(order);

        auditLogService.record(order, "DELIVERY_CONFIRMED", "Delivery confirmed by buyer=" + request.getBuyerConfirmed());
    }

    @Override
    @Transactional
    public void releaseFunds(UUID orderId, ReleaseFundsRequest request) {
        log.info("event=release_funds orderId={} reference={}", orderId, request.getExternalReference());
        EscrowOrder order = findOrder(orderId);

        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new InvalidStateException("Cannot release funds before delivery confirmation");
        }

        boolean blockedByDispute = disputeRepository.existsByOrderIdAndStatusIn(orderId,
                List.of(DisputeStatus.OPEN, DisputeStatus.UNDER_REVIEW));
        if (blockedByDispute) {
            throw new InvalidStateException("Cannot release funds while dispute is active");
        }

        if (transactionService.hasSuccessful(orderId, TransactionType.RELEASE)) {
            throw new BusinessLogicException("Funds are already released for this order");
        }

        transactionService.record(
                order,
                TransactionType.RELEASE,
                TransactionStatus.SUCCESS,
                order.getAmount(),
                request.getExternalReference()
        );

        order.setStatus(OrderStatus.FUNDS_RELEASED);
        escrowOrderRepository.save(order);

        auditLogService.record(order, "FUNDS_RELEASED", "Funds released with reference " + request.getExternalReference());
    }

    private EscrowOrder findOrder(UUID orderId) {
        return escrowOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }
}
