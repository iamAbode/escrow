package com.rapidbite.escrow.repository;

import com.rapidbite.escrow.entity.Dispute;
import com.rapidbite.escrow.enums.DisputeStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DisputeRepository extends JpaRepository<Dispute, UUID> {
    boolean existsByOrderIdAndStatusIn(UUID orderId, List<DisputeStatus> statuses);
    List<Dispute> findAllByOrderIdOrderByCreatedAtAsc(UUID orderId);
}
