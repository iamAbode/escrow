package com.rapidbite.escrow.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateSupportSessionRequest {

    @NotNull
    private UUID userId;

    private UUID orderId;
}
