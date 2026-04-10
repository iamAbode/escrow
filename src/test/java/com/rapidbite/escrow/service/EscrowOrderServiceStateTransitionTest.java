package com.rapidbite.escrow.service;

import com.rapidbite.escrow.dto.request.ConfirmDeliveryRequest;
import com.rapidbite.escrow.dto.request.ReleaseFundsRequest;
import com.rapidbite.escrow.dto.request.ShipOrderRequest;
import com.rapidbite.escrow.entity.EscrowOrder;
import com.rapidbite.escrow.entity.Shipment;
import com.rapidbite.escrow.enums.OrderStatus;
import com.rapidbite.escrow.exception.InvalidStateException;
import com.rapidbite.escrow.repository.DeliveryConfirmationRepository;
import com.rapidbite.escrow.repository.DisputeRepository;
import com.rapidbite.escrow.repository.EscrowOrderRepository;
import com.rapidbite.escrow.repository.ShipmentRepository;
import com.rapidbite.escrow.service.impl.DeliveryServiceImpl;
import com.rapidbite.escrow.service.impl.ShipmentServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EscrowOrderServiceStateTransitionTest {

    @Mock
    private EscrowOrderRepository escrowOrderRepository;
    @Mock
    private ShipmentRepository shipmentRepository;
    @Mock
    private AuditLogService auditLogService;

    @Mock
    private DeliveryConfirmationRepository deliveryConfirmationRepository;
    @Mock
    private DisputeRepository disputeRepository;
    @Mock
    private TransactionService transactionService;

    @InjectMocks
    private ShipmentServiceImpl shipmentService;

    @InjectMocks
    private DeliveryServiceImpl deliveryService;

    @Test
    void cannotShipBeforeFunding() {
        UUID orderId = UUID.randomUUID();
        EscrowOrder order = new EscrowOrder();
        order.setStatus(OrderStatus.CREATED);

        when(escrowOrderRepository.findById(orderId)).thenReturn(Optional.of(order));

        ShipOrderRequest request = new ShipOrderRequest();
        request.setCarrier("DHL");
        request.setTrackingNumber("T-1");

        assertThrows(InvalidStateException.class, () -> shipmentService.shipOrder(orderId, request));
    }

    @Test
    void cannotReleaseFundsBeforeDelivery() {
        UUID orderId = UUID.randomUUID();
        EscrowOrder order = new EscrowOrder();
        order.setStatus(OrderStatus.SHIPPED);

        when(escrowOrderRepository.findById(orderId)).thenReturn(Optional.of(order));

        ReleaseFundsRequest request = new ReleaseFundsRequest();
        request.setExternalReference("REL-1");

        assertThrows(InvalidStateException.class, () -> deliveryService.releaseFunds(orderId, request));
    }

    @Test
    void deliveryAndReleaseShouldWorkInValidState() {
        UUID orderId = UUID.randomUUID();
        EscrowOrder order = new EscrowOrder();
        order.setStatus(OrderStatus.SHIPPED);

        Shipment shipment = new Shipment();
        shipment.setId(UUID.randomUUID());
        shipment.setOrder(order);

        when(escrowOrderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(shipmentRepository.findByOrderId(orderId)).thenReturn(Optional.of(shipment));
        when(deliveryConfirmationRepository.existsByShipmentId(any())).thenReturn(false);
        when(disputeRepository.existsByOrderIdAndStatusIn(any(), any())).thenReturn(false);

        ConfirmDeliveryRequest confirm = new ConfirmDeliveryRequest();
        confirm.setBuyerConfirmed(true);

        assertDoesNotThrow(() -> deliveryService.confirmDelivery(orderId, confirm));

        order.setStatus(OrderStatus.DELIVERED);

        ReleaseFundsRequest release = new ReleaseFundsRequest();
        release.setExternalReference("REL-2");
        assertDoesNotThrow(() -> deliveryService.releaseFunds(orderId, release));
    }
}
