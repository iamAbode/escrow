package com.rapidbite.escrow.dto.response;

import com.rapidbite.escrow.enums.ConversationRole;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class SupportMessageResponse {
    UUID messageId;
    UUID sessionId;
    ConversationRole role;
    String content;
    Instant createdAt;
}
