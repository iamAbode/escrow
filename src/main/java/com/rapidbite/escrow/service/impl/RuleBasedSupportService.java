package com.rapidbite.escrow.service.impl;

import com.rapidbite.escrow.dto.response.SupportResponse;
import com.rapidbite.escrow.entity.Dispute;
import com.rapidbite.escrow.entity.EscrowOrder;
import com.rapidbite.escrow.entity.EscrowTransaction;
import com.rapidbite.escrow.enums.DisputeStatus;
import com.rapidbite.escrow.enums.OrderStatus;
import com.rapidbite.escrow.enums.TransactionStatus;
import com.rapidbite.escrow.enums.TransactionType;
import com.rapidbite.escrow.service.AiSupportService;
import com.rapidbite.escrow.support.SupportContext;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Optional;

@Service
public class RuleBasedSupportService implements AiSupportService {

    @Override
    public SupportResponse generateReply(SupportContext context) {
        String message = normalize(context.getLatestUserMessage());
        EscrowOrder order = context.getOrder();

        if (message.contains("human") || message.contains("agent") || message.contains("customer care")) {
            return response("I understand. I will connect you with a human support agent.", 0.95, true,
                    "User requested human assistance", "A support ticket will be created automatically.");
        }

        if (order == null) {
            return response("I could not find an order linked to this support session. Please share the order ID.",
                    0.4, true, "Order context missing", "Provide the order ID or create a new session with orderId.");
        }

        if (message.contains("where is my order") || message.contains("order status")) {
            return response("Your order status is " + order.getStatus() + ".", 0.9, false, null,
                    nextActionForStatus(order.getStatus()));
        }

        if (message.contains("payment not confirmed") || message.contains("payment") || message.contains("fund")) {
            boolean funded = context.getTransactions().stream()
                    .anyMatch(t -> t.getType() == TransactionType.FUNDING && t.getStatus() == TransactionStatus.SUCCESS);
            String reply = funded
                    ? "Payment is confirmed in escrow."
                    : "I do not see a successful funding transaction yet.";
            return response(reply, 0.88, false, null,
                    funded ? "Seller can proceed with shipping." : "Please verify payment link and payment reference.");
        }

        if (message.contains("item shipped") || message.contains("shipped") || message.contains("tracking")) {
            boolean shipped = order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.FUNDS_RELEASED;
            String reply = shipped
                    ? "The order has been marked as shipped."
                    : "The order is not marked as shipped yet.";
            return response(reply, 0.86, false, null,
                    shipped ? "Wait for delivery confirmation." : "Contact seller for dispatch timeline.");
        }

        if (message.contains("refund status") || message.contains("refund")) {
            boolean refunded = order.getStatus() == OrderStatus.REFUNDED;
            String reply = refunded
                    ? "Refund has been processed."
                    : "Refund is not marked as processed for this order.";
            return response(reply, 0.84, false, null,
                    refunded ? "Check your payment method for settlement timeline." : "You can request a refund if policy allows.");
        }

        if (message.contains("open dispute") || message.contains("dispute")) {
            Optional<Dispute> active = context.getDisputes().stream()
                    .filter(d -> d.getStatus() == DisputeStatus.OPEN || d.getStatus() == DisputeStatus.UNDER_REVIEW)
                    .max(Comparator.comparing(Dispute::getCreatedAt));

            if (active.isPresent()) {
                return response("There is an active dispute in status " + active.get().getStatus() + ".", 0.9,
                        false, null, "Wait for dispute review or add evidence to support.");
            }
            return response("There is no active dispute for this order.", 0.83,
                    false, null, "If needed, create a dispute with a detailed reason.");
        }

        return response(
                "I can help with order status, payment confirmation, shipment, refund status, and disputes. " +
                        "Please ask using one of these topics.",
                0.5,
                true,
                "Intent unclear",
                "Rephrase your question with order, payment, shipping, refund, or dispute details."
        );
    }

    private SupportResponse response(String reply, double confidence, boolean escalate, String escalationReason, String nextAction) {
        return SupportResponse.builder()
                .replyMessage(reply)
                .confidence(confidence)
                .escalate(escalate)
                .escalationReason(escalationReason)
                .suggestedNextAction(nextAction)
                .build();
    }

    private String normalize(String input) {
        return input == null ? "" : input.toLowerCase();
    }

    private String nextActionForStatus(OrderStatus status) {
        return switch (status) {
            case CREATED -> "Generate payment link first.";
            case PAYMENT_LINK_GENERATED -> "Complete payment to fund escrow.";
            case FUNDED -> "Seller should ship the item.";
            case SHIPPED -> "Confirm delivery after receiving the item.";
            case DELIVERED -> "Release funds if everything is correct.";
            case FUNDS_RELEASED -> "Order is completed financially.";
            case DISPUTED -> "Wait for dispute resolution or contact support.";
            case REFUNDED -> "Refund is complete.";
            case CANCELLED -> "Order is cancelled.";
        };
    }
}
