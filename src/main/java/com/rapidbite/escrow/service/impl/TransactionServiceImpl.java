package com.rapidbite.escrow.service.impl;

import com.rapidbite.escrow.entity.EscrowOrder;
import com.rapidbite.escrow.entity.EscrowTransaction;
import com.rapidbite.escrow.enums.TransactionStatus;
import com.rapidbite.escrow.enums.TransactionType;
import com.rapidbite.escrow.repository.EscrowTransactionRepository;
import com.rapidbite.escrow.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final EscrowTransactionRepository escrowTransactionRepository;

    @Override
    public EscrowTransaction record(EscrowOrder order, TransactionType type, TransactionStatus status, BigDecimal amount, String externalReference) {
        EscrowTransaction transaction = new EscrowTransaction();
        transaction.setOrder(order);
        transaction.setType(type);
        transaction.setStatus(status);
        transaction.setAmount(amount);
        transaction.setExternalReference(externalReference);
        return escrowTransactionRepository.save(transaction);
    }

    @Override
    public boolean hasSuccessful(UUID orderId, TransactionType type) {
        return escrowTransactionRepository.existsByOrderIdAndTypeAndStatus(orderId, type, TransactionStatus.SUCCESS);
    }

    @Override
    public List<EscrowTransaction> findAllByOrderId(UUID orderId) {
        return escrowTransactionRepository.findAllByOrderIdOrderByCreatedAtAsc(orderId);
    }
}
