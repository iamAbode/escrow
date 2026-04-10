package com.rapidbite.escrow.controller;

import com.rapidbite.escrow.dto.request.CreateSupportSessionRequest;
import com.rapidbite.escrow.dto.request.SupportMessageRequest;
import com.rapidbite.escrow.dto.response.ApiResponse;
import com.rapidbite.escrow.dto.response.SendSupportMessageResponse;
import com.rapidbite.escrow.dto.response.SupportMessageResponse;
import com.rapidbite.escrow.dto.response.SupportSessionResponse;
import com.rapidbite.escrow.service.SupportMessageService;
import com.rapidbite.escrow.service.SupportSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/support/sessions")
@RequiredArgsConstructor
@Tag(name = "Support", description = "AI and human support session APIs")
public class SupportController {

    private final SupportSessionService supportSessionService;
    private final SupportMessageService supportMessageService;

    @Operation(summary = "Create support session")
    @PostMapping
    public ApiResponse<SupportSessionResponse> createSession(@Valid @RequestBody CreateSupportSessionRequest request) {
        return ApiResponse.<SupportSessionResponse>builder()
                .timestamp(Instant.now())
                .message("Support session created")
                .data(supportSessionService.createSession(request))
                .build();
    }

    @Operation(summary = "Send message to support session")
    @PostMapping("/{sessionId}/messages")
    public ApiResponse<SendSupportMessageResponse> sendMessage(
            @PathVariable UUID sessionId,
            @Valid @RequestBody SupportMessageRequest request
    ) {
        return ApiResponse.<SendSupportMessageResponse>builder()
                .timestamp(Instant.now())
                .message("Message processed")
                .data(supportMessageService.sendMessage(sessionId, request))
                .build();
    }

    @Operation(summary = "Get support session")
    @GetMapping("/{sessionId}")
    public ApiResponse<SupportSessionResponse> getSession(@PathVariable UUID sessionId) {
        return ApiResponse.<SupportSessionResponse>builder()
                .timestamp(Instant.now())
                .message("Support session fetched")
                .data(supportSessionService.getSession(sessionId))
                .build();
    }

    @Operation(summary = "List support session messages")
    @GetMapping("/{sessionId}/messages")
    public ApiResponse<List<SupportMessageResponse>> getMessages(@PathVariable UUID sessionId) {
        return ApiResponse.<List<SupportMessageResponse>>builder()
                .timestamp(Instant.now())
                .message("Support messages fetched")
                .data(supportMessageService.listMessages(sessionId))
                .build();
    }
}
