package com.rapidbite.escrow.repository;

import com.rapidbite.escrow.entity.SupportSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SupportSessionRepository extends JpaRepository<SupportSession, UUID> {
    List<SupportSession> findAllByUserIdOrderByCreatedAtDesc(UUID userId);
}
