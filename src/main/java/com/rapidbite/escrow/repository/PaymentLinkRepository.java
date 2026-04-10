package com.rapidbite.escrow.repository;

import com.rapidbite.escrow.entity.PaymentLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentLinkRepository extends JpaRepository<PaymentLink, UUID> {
    Optional<PaymentLink> findTopByOrderIdOrderByCreatedAtDesc(UUID orderId);
}
