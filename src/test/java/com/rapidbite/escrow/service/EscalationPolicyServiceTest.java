package com.rapidbite.escrow.service;

import com.rapidbite.escrow.dto.response.SupportResponse;
import com.rapidbite.escrow.service.impl.EscalationPolicyServiceImpl;
import com.rapidbite.escrow.support.SupportContext;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EscalationPolicyServiceTest {

    private final EscalationPolicyServiceImpl service = new EscalationPolicyServiceImpl();

    @Test
    void shouldEscalateLowConfidence() {
        SupportResponse ai = SupportResponse.builder()
                .replyMessage("not sure")
                .confidence(0.2)
                .escalate(false)
                .build();

        SupportContext context = SupportContext.builder()
                .order(null)
                .transactions(List.of())
                .disputes(List.of())
                .history(List.of())
                .latestUserMessage("payment issue")
                .build();

        SupportResponse out = service.applyEscalationPolicy(ai, context);
        assertTrue(out.isEscalate());
    }

    @Test
    void shouldEscalateOnHumanKeyword() {
        SupportResponse ai = SupportResponse.builder()
                .replyMessage("ok")
                .confidence(0.95)
                .escalate(false)
                .build();

        SupportContext context = SupportContext.builder()
                .order(null)
                .transactions(List.of())
                .disputes(List.of())
                .history(List.of())
                .latestUserMessage("customer care please")
                .build();

        SupportResponse out = service.applyEscalationPolicy(ai, context);
        assertTrue(out.isEscalate());
    }
}
