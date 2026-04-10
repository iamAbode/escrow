package com.rapidbite.escrow.service.impl;

import com.rapidbite.escrow.dto.request.ShipOrderRequest;
import com.rapidbite.escrow.entity.EscrowOrder;
import com.rapidbite.escrow.entity.Shipment;
import com.rapidbite.escrow.enums.OrderStatus;
import com.rapidbite.escrow.exception.InvalidStateException;
import com.rapidbite.escrow.exception.ResourceNotFoundException;
import com.rapidbite.escrow.repository.EscrowOrderRepository;
import com.rapidbite.escrow.repository.ShipmentRepository;
import com.rapidbite.escrow.service.AuditLogService;
import com.rapidbite.escrow.service.ShipmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShipmentServiceImpl implements ShipmentService {

    private final EscrowOrderRepository escrowOrderRepository;
    private final ShipmentRepository shipmentRepository;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public void shipOrder(UUID orderId, ShipOrderRequest request) {
        log.info("event=ship_order orderId={} carrier={} tracking={}", orderId, request.getCarrier(), request.getTrackingNumber());
        EscrowOrder order = escrowOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if (order.getStatus() != OrderStatus.FUNDED) {
            throw new InvalidStateException("Cannot ship before escrow is funded");
        }

        Shipment shipment = shipmentRepository.findByOrderId(orderId).orElseGet(Shipment::new);
        shipment.setOrder(order);
        shipment.setCarrier(request.getCarrier());
        shipment.setTrackingNumber(request.getTrackingNumber());
        shipment.setShippedAt(Instant.now());
        shipmentRepository.save(shipment);

        order.setStatus(OrderStatus.SHIPPED);
        escrowOrderRepository.save(order);

        auditLogService.record(order, "ORDER_SHIPPED", "Shipped via " + request.getCarrier() + " with tracking " + request.getTrackingNumber());
    }
}
