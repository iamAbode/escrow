package com.rapidbite.escrow.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ResolveDisputeRequest {

    @NotNull
    private Boolean releaseToSeller;

    private String resolutionNote;
}
