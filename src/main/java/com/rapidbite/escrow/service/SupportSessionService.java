package com.rapidbite.escrow.service;

import com.rapidbite.escrow.dto.request.CreateSupportSessionRequest;
import com.rapidbite.escrow.dto.response.SupportSessionResponse;
import com.rapidbite.escrow.entity.SupportSession;

import java.util.UUID;

public interface SupportSessionService {
    SupportSessionResponse createSession(CreateSupportSessionRequest request);
    SupportSessionResponse getSession(UUID sessionId);
    SupportSession getEntity(UUID sessionId);
}
