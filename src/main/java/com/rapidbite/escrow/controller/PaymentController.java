package com.rapidbite.escrow.controller;

import com.rapidbite.escrow.dto.request.FundEscrowRequest;
import com.rapidbite.escrow.dto.response.ApiResponse;
import com.rapidbite.escrow.dto.response.GeneratePaymentLinkResponse;
import com.rapidbite.escrow.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Escrow payment operations")
public class PaymentController {

    private final PaymentService paymentService;

    @Operation(summary = "Generate payment link")
    @PostMapping("/{orderId}/link")
    public ApiResponse<GeneratePaymentLinkResponse> generatePaymentLink(@PathVariable UUID orderId) {
        return ApiResponse.<GeneratePaymentLinkResponse>builder()
                .timestamp(Instant.now())
                .message("Payment link generated successfully")
                .data(paymentService.generatePaymentLink(orderId))
                .build();
    }

    @Operation(summary = "Fund escrow")
    @PostMapping("/{orderId}/fund")
    public ApiResponse<Void> fundEscrow(@PathVariable UUID orderId, @Valid @RequestBody FundEscrowRequest request) {
        paymentService.fundEscrow(orderId, request);
        return ApiResponse.<Void>builder()
                .timestamp(Instant.now())
                .message("Escrow funded successfully")
                .data(null)
                .build();
    }
}
