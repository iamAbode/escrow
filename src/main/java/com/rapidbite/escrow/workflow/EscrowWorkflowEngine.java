package com.rapidbite.escrow.workflow;

import com.rapidbite.escrow.entity.EscrowOrder;
import com.rapidbite.escrow.enums.OrderStatus;
import org.springframework.stereotype.Component;

@Component
public class EscrowWorkflowEngine {

    public void markFunded(EscrowOrder order) {
        order.setStatus(OrderStatus.FUNDED);
    }

    public void markShipped(EscrowOrder order) {
        order.setStatus(OrderStatus.SHIPPED);
    }

    public void markCompleted(EscrowOrder order) {
        order.setStatus(OrderStatus.FUNDS_RELEASED);
    }
}
