package com.rapidbite.escrow.service;

import com.rapidbite.escrow.dto.request.SupportMessageRequest;
import com.rapidbite.escrow.dto.response.SendSupportMessageResponse;
import com.rapidbite.escrow.dto.response.SupportMessageResponse;

import java.util.List;
import java.util.UUID;

public interface SupportMessageService {
    SendSupportMessageResponse sendMessage(UUID sessionId, SupportMessageRequest request);
    List<SupportMessageResponse> listMessages(UUID sessionId);
}
