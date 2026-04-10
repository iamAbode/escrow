package com.rapidbite.escrow.service;

import com.rapidbite.escrow.entity.SupportMessage;

import java.util.List;
import java.util.UUID;

public interface ConversationMemoryService {
    List<SupportMessage> loadHistory(UUID sessionId);
    String transcript(UUID sessionId);
}
