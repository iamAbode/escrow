package com.rapidbite.escrow.service;

import com.rapidbite.escrow.entity.SupportTicket;

import java.util.List;
import java.util.UUID;

public interface SupportTicketService {
    SupportTicket createEscalationTicket(UUID sessionId, String reason, String transcript);
    SupportTicket getById(UUID id);
    List<SupportTicket> getAll();
}
