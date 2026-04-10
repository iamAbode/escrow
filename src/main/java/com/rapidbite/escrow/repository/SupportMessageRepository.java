package com.rapidbite.escrow.repository;

import com.rapidbite.escrow.entity.SupportMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SupportMessageRepository extends JpaRepository<SupportMessage, UUID> {
    List<SupportMessage> findAllBySessionIdOrderByCreatedAtAsc(UUID sessionId);
}
