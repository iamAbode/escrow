package com.rapidbite.escrow.dto.response;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class GeneratePaymentLinkResponse {
    UUID orderId;
    UUID paymentLinkId;
    String paymentUrl;
    Instant expiresAt;
    Boolean active;
}
