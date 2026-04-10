package com.rapidbite.escrow.service.impl;

import com.rapidbite.escrow.dto.request.SupportMessageRequest;
import com.rapidbite.escrow.dto.response.SendSupportMessageResponse;
import com.rapidbite.escrow.dto.response.SupportMessageResponse;
import com.rapidbite.escrow.dto.response.SupportResponse;
import com.rapidbite.escrow.entity.SupportMessage;
import com.rapidbite.escrow.entity.SupportSession;
import com.rapidbite.escrow.enums.AiProvider;
import com.rapidbite.escrow.enums.ConversationRole;
import com.rapidbite.escrow.repository.SupportMessageRepository;
import com.rapidbite.escrow.service.AiSupportService;
import com.rapidbite.escrow.service.ConversationMemoryService;
import com.rapidbite.escrow.service.EscalationPolicyService;
import com.rapidbite.escrow.service.SupportContextAssembler;
import com.rapidbite.escrow.service.SupportMessageService;
import com.rapidbite.escrow.service.SupportSessionService;
import com.rapidbite.escrow.service.SupportTicketService;
import com.rapidbite.escrow.support.SupportContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupportMessageServiceImpl implements SupportMessageService {

    private final SupportSessionService supportSessionService;
    private final SupportMessageRepository supportMessageRepository;
    private final SupportContextAssembler supportContextAssembler;
    private final EscalationPolicyService escalationPolicyService;
    private final SupportTicketService supportTicketService;
    private final ConversationMemoryService conversationMemoryService;

    private final OpenAiResponsesSupportService openAiResponsesSupportService;
    private final RuleBasedSupportService ruleBasedSupportService;

    @Value("${app.ai.provider:NONE}")
    private AiProvider provider;

    @Value("${openai.api-key:}")
    private String openAiApiKey;

    @Override
    @Transactional
    public SendSupportMessageResponse sendMessage(UUID sessionId, SupportMessageRequest request) {
        log.info("event=support_message_received sessionId={}", sessionId);
        SupportSession session = supportSessionService.getEntity(sessionId);

        SupportMessage userMessage = new SupportMessage();
        userMessage.setSession(session);
        userMessage.setRole(ConversationRole.USER);
        userMessage.setContent(request.getMessage());
        SupportMessage savedUserMessage = supportMessageRepository.save(userMessage);

        SupportContext context = supportContextAssembler.assemble(session, request.getMessage());

        AiSupportService aiService = selectAiService();
        SupportResponse aiResponse = aiService.generateReply(context);
        SupportResponse finalResponse = escalationPolicyService.applyEscalationPolicy(aiResponse, context);

        SupportMessage assistantMessage = new SupportMessage();
        assistantMessage.setSession(session);
        assistantMessage.setRole(ConversationRole.AI_ASSISTANT);
        assistantMessage.setContent(finalResponse.getReplyMessage());
        SupportMessage savedAssistantMessage = supportMessageRepository.save(assistantMessage);

        if (finalResponse.isEscalate() && session.getTicket() == null) {
            String transcript = conversationMemoryService.transcript(sessionId);
            supportTicketService.createEscalationTicket(
                    sessionId,
                    finalResponse.getEscalationReason() == null ? "Escalation requested" : finalResponse.getEscalationReason(),
                    transcript
            );
        }

        return SendSupportMessageResponse.builder()
                .userMessage(toResponse(savedUserMessage))
                .assistantMessage(toResponse(savedAssistantMessage))
                .support(finalResponse)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupportMessageResponse> listMessages(UUID sessionId) {
        supportSessionService.getEntity(sessionId);
        return supportMessageRepository.findAllBySessionIdOrderByCreatedAtAsc(sessionId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private AiSupportService selectAiService() {
        boolean openAiEnabled = provider == AiProvider.OPENAI && openAiApiKey != null && !openAiApiKey.isBlank();
        return openAiEnabled ? openAiResponsesSupportService : ruleBasedSupportService;
    }

    private SupportMessageResponse toResponse(SupportMessage message) {
        return SupportMessageResponse.builder()
                .messageId(message.getId())
                .sessionId(message.getSession().getId())
                .role(message.getRole())
                .content(message.getContent())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
