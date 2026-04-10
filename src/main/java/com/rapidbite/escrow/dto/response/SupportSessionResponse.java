package com.rapidbite.escrow.dto.response;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class SupportSessionResponse {
    UUID sessionId;
    UUID userId;
    UUID orderId;
    UUID ticketId;
    Instant createdAt;
}
