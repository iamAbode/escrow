package com.rapidbite.escrow.dto.response;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SupportResponse {
    String replyMessage;
    double confidence;
    boolean escalate;
    String escalationReason;
    String suggestedNextAction;
}
