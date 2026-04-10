package com.rapidbite.escrow.service.impl;

import com.rapidbite.escrow.dto.response.SupportResponse;
import com.rapidbite.escrow.entity.Dispute;
import com.rapidbite.escrow.entity.EscrowOrder;
import com.rapidbite.escrow.entity.EscrowTransaction;
import com.rapidbite.escrow.entity.SupportMessage;
import com.rapidbite.escrow.service.AiSupportService;
import com.rapidbite.escrow.support.SupportContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OpenAiResponsesSupportService implements AiSupportService {

    private final ObjectProvider<ChatClient.Builder> chatClientBuilderProvider;

    @Override
    public SupportResponse generateReply(SupportContext context) {
        try {
            ChatClient.Builder builder = chatClientBuilderProvider.getIfAvailable();
            if (builder == null) {
                return lowConfidence("AI provider is not configured.");
            }
            ChatClient chatClient = builder.build();
            String input = buildInput(context);

            String text = chatClient.prompt()
                    .user(input)
                    .call()
                    .content();

            if (text == null || text.isBlank()) {
                return lowConfidence("I could not confidently answer from the available data.");
            }

            return SupportResponse.builder()
                    .replyMessage(text)
                    .confidence(0.72)
                    .escalate(false)
                    .escalationReason(null)
                    .suggestedNextAction("If this does not resolve your issue, request human support.")
                    .build();
        } catch (Exception ex) {
            log.warn("Spring AI OpenAI call failed, fallback should handle this", ex);
            return lowConfidence("AI provider is temporarily unavailable.");
        }
    }

    private SupportResponse lowConfidence(String msg) {
        return SupportResponse.builder()
                .replyMessage(msg)
                .confidence(0.35)
                .escalate(true)
                .escalationReason("AI provider unavailable or uncertain")
                .suggestedNextAction("Escalate to human support")
                .build();
    }

    private String buildInput(SupportContext context) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are escrow support AI. Use only facts from provided database context. ")
                .append("If data is missing, explicitly say it is unavailable and do not guess.\n\n");

        EscrowOrder order = context.getOrder();
        if (order == null) {
            sb.append("Order: NONE\n");
        } else {
            sb.append("Order:\n")
                    .append("- id: ").append(order.getId()).append("\n")
                    .append("- status: ").append(order.getStatus()).append("\n")
                    .append("- amount: ").append(order.getAmount()).append("\n")
                    .append("- item: ").append(order.getItemName()).append("\n");
        }

        sb.append("Transactions:\n");
        List<EscrowTransaction> txs = context.getTransactions();
        if (txs.isEmpty()) {
            sb.append("- none\n");
        } else {
            for (EscrowTransaction tx : txs) {
                sb.append("- ").append(tx.getType())
                        .append(" status=").append(tx.getStatus())
                        .append(" amount=").append(tx.getAmount())
                        .append(" ref=").append(tx.getExternalReference())
                        .append("\n");
            }
        }

        sb.append("Disputes:\n");
        List<Dispute> disputes = context.getDisputes();
        if (disputes.isEmpty()) {
            sb.append("- none\n");
        } else {
            for (Dispute dispute : disputes) {
                sb.append("- status=").append(dispute.getStatus())
                        .append(" reason=").append(dispute.getReason())
                        .append("\n");
            }
        }

        sb.append("Conversation history:\n");
        for (SupportMessage m : context.getHistory()) {
            sb.append("- ").append(m.getRole()).append(": ").append(m.getContent()).append("\n");
        }

        sb.append("\nUser latest message: ").append(context.getLatestUserMessage()).append("\n")
                .append("Respond concisely and include one suggested next action.");

        return sb.toString();
    }
}
