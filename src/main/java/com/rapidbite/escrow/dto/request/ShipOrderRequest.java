package com.rapidbite.escrow.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ShipOrderRequest {

    @NotBlank
    private String carrier;

    @NotBlank
    private String trackingNumber;
}
