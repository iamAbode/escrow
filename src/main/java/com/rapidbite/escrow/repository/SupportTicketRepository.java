package com.rapidbite.escrow.repository;

import com.rapidbite.escrow.entity.SupportTicket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, UUID> {
    List<SupportTicket> findAllByCreatedByIdOrderByCreatedAtDesc(UUID userId);
}
