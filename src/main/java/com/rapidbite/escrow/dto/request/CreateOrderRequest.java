package com.rapidbite.escrow.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class CreateOrderRequest {

    @NotNull
    private UUID buyerId;

    @NotNull
    private UUID sellerId;

    @NotBlank
    private String itemName;

    private String itemDescription;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal amount;
}
