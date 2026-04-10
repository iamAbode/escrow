package com.rapidbite.escrow.repository;

import com.rapidbite.escrow.entity.Refund;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RefundRepository extends JpaRepository<Refund, UUID> {
    List<Refund> findAllByOrderIdOrderByCreatedAtAsc(UUID orderId);
}
