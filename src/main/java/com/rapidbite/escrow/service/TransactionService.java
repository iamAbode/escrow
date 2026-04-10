package com.rapidbite.escrow.service;

import com.rapidbite.escrow.entity.EscrowOrder;
import com.rapidbite.escrow.entity.EscrowTransaction;
import com.rapidbite.escrow.enums.TransactionStatus;
import com.rapidbite.escrow.enums.TransactionType;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface TransactionService {
    EscrowTransaction record(EscrowOrder order, TransactionType type, TransactionStatus status, BigDecimal amount, String externalReference);
    boolean hasSuccessful(UUID orderId, TransactionType type);
    List<EscrowTransaction> findAllByOrderId(UUID orderId);
}
