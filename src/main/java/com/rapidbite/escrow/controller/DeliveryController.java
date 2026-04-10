package com.rapidbite.escrow.controller;

import com.rapidbite.escrow.dto.request.ConfirmDeliveryRequest;
import com.rapidbite.escrow.dto.request.ReleaseFundsRequest;
import com.rapidbite.escrow.dto.response.ApiResponse;
import com.rapidbite.escrow.service.DeliveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/delivery")
@RequiredArgsConstructor
@Tag(name = "Delivery", description = "Delivery confirmation and funds release")
public class DeliveryController {

    private final DeliveryService deliveryService;

    @Operation(summary = "Confirm delivery")
    @PostMapping("/{orderId}/confirm")
    public ApiResponse<Void> confirmDelivery(@PathVariable UUID orderId, @Valid @RequestBody ConfirmDeliveryRequest request) {
        deliveryService.confirmDelivery(orderId, request);
        return ApiResponse.<Void>builder()
                .timestamp(Instant.now())
                .message("Delivery confirmed successfully")
                .data(null)
                .build();
    }

    @Operation(summary = "Release funds to seller")
    @PostMapping("/{orderId}/release")
    public ApiResponse<Void> releaseFunds(@PathVariable UUID orderId, @Valid @RequestBody ReleaseFundsRequest request) {
        deliveryService.releaseFunds(orderId, request);
        return ApiResponse.<Void>builder()
                .timestamp(Instant.now())
                .message("Funds released successfully")
                .data(null)
                .build();
    }
}
