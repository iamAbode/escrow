package com.rapidbite.escrow.service;

import com.rapidbite.escrow.dto.response.SupportResponse;
import com.rapidbite.escrow.entity.EscrowOrder;
import com.rapidbite.escrow.enums.OrderStatus;
import com.rapidbite.escrow.service.impl.RuleBasedSupportService;
import com.rapidbite.escrow.support.SupportContext;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RuleBasedSupportServiceTest {

    private final RuleBasedSupportService service = new RuleBasedSupportService();

    @Test
    void shouldAnswerWhereIsMyOrderFromDbContext() {
        EscrowOrder order = new EscrowOrder();
        order.setStatus(OrderStatus.SHIPPED);

        SupportContext context = SupportContext.builder()
                .order(order)
                .transactions(List.of())
                .disputes(List.of())
                .history(List.of())
                .latestUserMessage("where is my order")
                .build();

        SupportResponse response = service.generateReply(context);
        assertTrue(response.getReplyMessage().contains("SHIPPED"));
        assertFalse(response.isEscalate());
    }

    @Test
    void shouldEscalateWhenHumanRequested() {
        SupportContext context = SupportContext.builder()
                .order(null)
                .transactions(List.of())
                .disputes(List.of())
                .history(List.of())
                .latestUserMessage("I want a human agent")
                .build();

        SupportResponse response = service.generateReply(context);
        assertTrue(response.isEscalate());
        assertNotNull(response.getEscalationReason());
    }
}
