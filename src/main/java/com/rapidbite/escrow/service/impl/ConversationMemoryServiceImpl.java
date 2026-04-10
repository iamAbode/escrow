package com.rapidbite.escrow.service.impl;

import com.rapidbite.escrow.entity.SupportMessage;
import com.rapidbite.escrow.repository.SupportMessageRepository;
import com.rapidbite.escrow.service.ConversationMemoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConversationMemoryServiceImpl implements ConversationMemoryService {

    private final SupportMessageRepository supportMessageRepository;

    @Override
    public List<SupportMessage> loadHistory(UUID sessionId) {
        return supportMessageRepository.findAllBySessionIdOrderByCreatedAtAsc(sessionId);
    }

    @Override
    public String transcript(UUID sessionId) {
        List<SupportMessage> messages = loadHistory(sessionId);
        StringBuilder sb = new StringBuilder();
        for (SupportMessage message : messages) {
            sb.append(message.getRole().name()).append(": ").append(message.getContent()).append("\n");
        }
        return sb.toString();
    }
}
