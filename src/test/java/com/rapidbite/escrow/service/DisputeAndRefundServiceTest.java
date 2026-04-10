package com.rapidbite.escrow.service;

import com.rapidbite.escrow.dto.request.RaiseDisputeRequest;
import com.rapidbite.escrow.dto.request.RefundRequest;
import com.rapidbite.escrow.entity.Dispute;
import com.rapidbite.escrow.entity.EscrowOrder;
import com.rapidbite.escrow.entity.Refund;
import com.rapidbite.escrow.enums.OrderStatus;
import com.rapidbite.escrow.exception.InvalidStateException;
import com.rapidbite.escrow.repository.DisputeRepository;
import com.rapidbite.escrow.repository.EscrowOrderRepository;
import com.rapidbite.escrow.repository.RefundRepository;
import com.rapidbite.escrow.service.impl.DisputeServiceImpl;
import com.rapidbite.escrow.service.impl.RefundServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DisputeAndRefundServiceTest {

    @Mock
    private EscrowOrderRepository escrowOrderRepository;
    @Mock
    private DisputeRepository disputeRepository;
    @Mock
    private AuditLogService auditLogService;

    @Mock
    private RefundRepository refundRepository;
    @Mock
    private TransactionService transactionService;

    @InjectMocks
    private DisputeServiceImpl disputeService;

    @InjectMocks
    private RefundServiceImpl refundService;

    @Test
    void raiseDisputeShouldFailForCreatedOrder() {
        UUID orderId = UUID.randomUUID();
        EscrowOrder order = new EscrowOrder();
        order.setStatus(OrderStatus.CREATED);

        when(escrowOrderRepository.findById(orderId)).thenReturn(Optional.of(order));

        RaiseDisputeRequest request = new RaiseDisputeRequest();
        request.setReason("item damaged");

        assertThrows(InvalidStateException.class, () -> disputeService.raiseDispute(orderId, request));
    }

    @Test
    void refundAfterFundsReleasedRequiresAdminOverride() {
        UUID orderId = UUID.randomUUID();
        EscrowOrder order = new EscrowOrder();
        order.setStatus(OrderStatus.FUNDS_RELEASED);

        when(escrowOrderRepository.findById(orderId)).thenReturn(Optional.of(order));

        RefundRequest request = new RefundRequest();
        request.setAmount(new BigDecimal("10.00"));
        request.setReason("manual review");
        request.setAdminOverride(false);

        assertThrows(InvalidStateException.class, () -> refundService.refund(orderId, request));
    }

    @Test
    void refundAfterFundsReleasedWithAdminOverrideShouldPass() {
        UUID orderId = UUID.randomUUID();
        EscrowOrder order = new EscrowOrder();
        order.setStatus(OrderStatus.FUNDS_RELEASED);
        order.setAmount(new BigDecimal("15.00"));

        Refund saved = new Refund();
        saved.setId(UUID.randomUUID());

        when(escrowOrderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(refundRepository.save(any(Refund.class))).thenReturn(saved);

        RefundRequest request = new RefundRequest();
        request.setAmount(new BigDecimal("10.00"));
        request.setReason("manual override");
        request.setAdminOverride(true);

        assertDoesNotThrow(() -> refundService.refund(orderId, request));
    }

    @Test
    void raiseDisputeShouldPassForFundedOrder() {
        UUID orderId = UUID.randomUUID();
        EscrowOrder order = new EscrowOrder();
        order.setStatus(OrderStatus.FUNDED);

        Dispute saved = new Dispute();
        saved.setId(UUID.randomUUID());

        when(escrowOrderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(disputeRepository.existsByOrderIdAndStatusIn(any(), any())).thenReturn(false);
        when(disputeRepository.save(any(Dispute.class))).thenReturn(saved);

        RaiseDisputeRequest request = new RaiseDisputeRequest();
        request.setReason("payment issue");

        assertDoesNotThrow(() -> disputeService.raiseDispute(orderId, request));
    }
}
