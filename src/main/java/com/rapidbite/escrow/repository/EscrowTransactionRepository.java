package com.rapidbite.escrow.repository;

import com.rapidbite.escrow.entity.EscrowTransaction;
import com.rapidbite.escrow.enums.TransactionStatus;
import com.rapidbite.escrow.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EscrowTransactionRepository extends JpaRepository<EscrowTransaction, UUID> {
    boolean existsByOrderIdAndTypeAndStatus(UUID orderId, TransactionType type, TransactionStatus status);
    List<EscrowTransaction> findAllByOrderIdOrderByCreatedAtAsc(UUID orderId);
}
