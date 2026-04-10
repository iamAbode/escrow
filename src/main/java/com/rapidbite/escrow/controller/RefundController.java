package com.rapidbite.escrow.controller;

import com.rapidbite.escrow.dto.request.RefundRequest;
import com.rapidbite.escrow.dto.response.ApiResponse;
import com.rapidbite.escrow.service.RefundService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/refunds")
@RequiredArgsConstructor
@Tag(name = "Refunds", description = "Refund processing")
public class RefundController {

    private final RefundService refundService;

    @Operation(summary = "Process refund")
    @PostMapping("/{orderId}")
    public ApiResponse<UUID> refund(@PathVariable UUID orderId, @Valid @RequestBody RefundRequest request) {
        return ApiResponse.<UUID>builder()
                .timestamp(Instant.now())
                .message("Refund processed successfully")
                .data(refundService.refund(orderId, request))
                .build();
    }
}
