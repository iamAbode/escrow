package com.rapidbite.escrow.service.impl;

import com.rapidbite.escrow.entity.SupportSession;
import com.rapidbite.escrow.entity.SupportTicket;
import com.rapidbite.escrow.enums.TicketStatus;
import com.rapidbite.escrow.exception.ResourceNotFoundException;
import com.rapidbite.escrow.repository.SupportSessionRepository;
import com.rapidbite.escrow.repository.SupportTicketRepository;
import com.rapidbite.escrow.service.SupportTicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupportTicketServiceImpl implements SupportTicketService {

    private final SupportTicketRepository supportTicketRepository;
    private final SupportSessionRepository supportSessionRepository;

    @Override
    @Transactional
    public SupportTicket createEscalationTicket(UUID sessionId, String reason, String transcript) {
        SupportSession session = supportSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Support session not found: " + sessionId));

        SupportTicket ticket = new SupportTicket();
        ticket.setCreatedBy(session.getUser());
        ticket.setOrder(session.getOrder());
        ticket.setSessionId(session.getId());
        ticket.setSubject("Escalated support request");
        ticket.setDescription(transcript);
        ticket.setEscalationReason(reason);
        ticket.setStatus(TicketStatus.OPEN);

        SupportTicket saved = supportTicketRepository.save(ticket);
        session.setTicket(saved);
        supportSessionRepository.save(session);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public SupportTicket getById(UUID id) {
        return supportTicketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Support ticket not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupportTicket> getAll() {
        return supportTicketRepository.findAll();
    }
}
