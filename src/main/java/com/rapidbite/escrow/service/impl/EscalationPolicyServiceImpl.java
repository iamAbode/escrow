package com.rapidbite.escrow.service.impl;

import com.rapidbite.escrow.dto.response.SupportResponse;
import com.rapidbite.escrow.service.EscalationPolicyService;
import com.rapidbite.escrow.support.SupportContext;
import org.springframework.stereotype.Service;

@Service
public class EscalationPolicyServiceImpl implements EscalationPolicyService {

    @Override
    public SupportResponse applyEscalationPolicy(SupportResponse aiResponse, SupportContext context) {
        String message = context.getLatestUserMessage() == null ? "" : context.getLatestUserMessage().toLowerCase();

        boolean userRequestedHuman = message.contains("human")
                || message.contains("agent")
                || message.contains("customer care");

        boolean missingData = context.getOrder() == null;
        boolean lowConfidence = aiResponse.getConfidence() < 0.55;
        boolean complexDispute = message.contains("dispute") && message.contains("legal");

        if (userRequestedHuman) {
            return withEscalation(aiResponse, "User requested human support");
        }
        if (lowConfidence) {
            return withEscalation(aiResponse, "AI confidence is low");
        }
        if (missingData && (message.contains("order") || message.contains("payment") || message.contains("refund") || message.contains("shipped"))) {
            return withEscalation(aiResponse, "Missing order context for request");
        }
        if (complexDispute) {
            return withEscalation(aiResponse, "Complex dispute requires human review");
        }

        return aiResponse;
    }

    private SupportResponse withEscalation(SupportResponse response, String reason) {
        return SupportResponse.builder()
                .replyMessage(response.getReplyMessage())
                .confidence(response.getConfidence())
                .escalate(true)
                .escalationReason(reason)
                .suggestedNextAction("A human support ticket will be opened")
                .build();
    }
}
