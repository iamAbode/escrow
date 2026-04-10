package com.rapidbite.escrow.controller;

import com.rapidbite.escrow.dto.request.ShipOrderRequest;
import com.rapidbite.escrow.dto.response.ApiResponse;
import com.rapidbite.escrow.service.ShipmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/shipments")
@RequiredArgsConstructor
@Tag(name = "Shipments", description = "Shipment handling")
public class ShipmentController {

    private final ShipmentService shipmentService;

    @Operation(summary = "Mark order as shipped")
    @PostMapping("/{orderId}/ship")
    public ApiResponse<Void> shipOrder(@PathVariable UUID orderId, @Valid @RequestBody ShipOrderRequest request) {
        shipmentService.shipOrder(orderId, request);
        return ApiResponse.<Void>builder()
                .timestamp(Instant.now())
                .message("Order shipped successfully")
                .data(null)
                .build();
    }
}
