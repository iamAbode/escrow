package com.rapidbite.escrow.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ConfirmDeliveryRequest {

    @NotNull
    private Boolean buyerConfirmed;
}
