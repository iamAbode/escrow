package com.rapidbite.escrow.repository;

import com.rapidbite.escrow.entity.EscrowOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EscrowOrderRepository extends JpaRepository<EscrowOrder, UUID> {
}
