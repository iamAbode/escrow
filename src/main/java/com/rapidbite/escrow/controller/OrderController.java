package com.rapidbite.escrow.controller;

import com.rapidbite.escrow.dto.request.CreateOrderRequest;
import com.rapidbite.escrow.dto.response.ApiResponse;
import com.rapidbite.escrow.dto.response.CreateOrderResponse;
import com.rapidbite.escrow.dto.response.OrderTimelineResponse;
import com.rapidbite.escrow.service.EscrowOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Escrow order lifecycle endpoints")
public class OrderController {

    private final EscrowOrderService escrowOrderService;

    @Operation(summary = "Create escrow order")
    @PostMapping
    public ApiResponse<CreateOrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return ApiResponse.<CreateOrderResponse>builder()
                .timestamp(Instant.now())
                .message("Order created successfully")
                .data(escrowOrderService.createOrder(request))
                .build();
    }

    @Operation(summary = "Get order by ID")
    @GetMapping("/{orderId}")
    public ApiResponse<CreateOrderResponse> getOrder(@PathVariable UUID orderId) {
        return ApiResponse.<CreateOrderResponse>builder()
                .timestamp(Instant.now())
                .message("Order fetched successfully")
                .data(escrowOrderService.getOrder(orderId))
                .build();
    }

    @Operation(summary = "Get order timeline")
    @GetMapping("/{orderId}/timeline")
    public ApiResponse<OrderTimelineResponse> getTimeline(@PathVariable UUID orderId) {
        return ApiResponse.<OrderTimelineResponse>builder()
                .timestamp(Instant.now())
                .message("Order timeline fetched successfully")
                .data(escrowOrderService.getTimeline(orderId))
                .build();
    }
}
