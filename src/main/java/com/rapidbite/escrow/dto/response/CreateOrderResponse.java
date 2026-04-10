package com.rapidbite.escrow.dto.response;

import com.rapidbite.escrow.enums.OrderStatus;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class CreateOrderResponse {
    UUID orderId;
    UUID buyerId;
    UUID sellerId;
    String itemName;
    String itemDescription;
    BigDecimal amount;
    OrderStatus status;
    Instant createdAt;
    Instant updatedAt;
}
