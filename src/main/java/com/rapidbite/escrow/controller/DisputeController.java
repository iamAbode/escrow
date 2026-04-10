package com.rapidbite.escrow.controller;

import com.rapidbite.escrow.dto.request.RaiseDisputeRequest;
import com.rapidbite.escrow.dto.request.ResolveDisputeRequest;
import com.rapidbite.escrow.dto.response.ApiResponse;
import com.rapidbite.escrow.service.DisputeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/disputes")
@RequiredArgsConstructor
@Tag(name = "Disputes", description = "Dispute raising and resolution")
public class DisputeController {

    private final DisputeService disputeService;

    @Operation(summary = "Raise dispute for an order")
    @PostMapping("/{orderId}/raise")
    public ApiResponse<UUID> raiseDispute(@PathVariable UUID orderId, @Valid @RequestBody RaiseDisputeRequest request) {
        return ApiResponse.<UUID>builder()
                .timestamp(Instant.now())
                .message("Dispute raised successfully")
                .data(disputeService.raiseDispute(orderId, request))
                .build();
    }

    @Operation(summary = "Resolve dispute")
    @PostMapping("/{disputeId}/resolve")
    public ApiResponse<Void> resolveDispute(@PathVariable UUID disputeId, @Valid @RequestBody ResolveDisputeRequest request) {
        disputeService.resolveDispute(disputeId, request);
        return ApiResponse.<Void>builder()
                .timestamp(Instant.now())
                .message("Dispute resolved successfully")
                .data(null)
                .build();
    }
}
