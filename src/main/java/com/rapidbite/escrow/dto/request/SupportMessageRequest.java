package com.rapidbite.escrow.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SupportMessageRequest {

    @NotBlank
    private String message;
}
