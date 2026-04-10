package com.rapidbite.escrow.service.impl;

import com.rapidbite.escrow.entity.Dispute;
import com.rapidbite.escrow.entity.EscrowOrder;
import com.rapidbite.escrow.entity.EscrowTransaction;
import com.rapidbite.escrow.entity.SupportMessage;
import com.rapidbite.escrow.entity.SupportSession;
import com.rapidbite.escrow.repository.DisputeRepository;
import com.rapidbite.escrow.repository.EscrowTransactionRepository;
import com.rapidbite.escrow.service.ConversationMemoryService;
import com.rapidbite.escrow.service.SupportContextAssembler;
import com.rapidbite.escrow.support.SupportContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupportContextAssemblerImpl implements SupportContextAssembler {

    private final ConversationMemoryService conversationMemoryService;
    private final EscrowTransactionRepository escrowTransactionRepository;
    private final DisputeRepository disputeRepository;

    @Override
    public SupportContext assemble(SupportSession session, String latestUserMessage) {
        UUID sessionId = session.getId();
        List<SupportMessage> history = conversationMemoryService.loadHistory(sessionId);

        EscrowOrder order = session.getOrder();
        List<EscrowTransaction> transactions = List.of();
        List<Dispute> disputes = List.of();

        if (order != null) {
            transactions = escrowTransactionRepository.findAllByOrderIdOrderByCreatedAtAsc(order.getId());
            disputes = disputeRepository.findAllByOrderIdOrderByCreatedAtAsc(order.getId());
        }

        return SupportContext.builder()
                .order(order)
                .transactions(transactions)
                .disputes(disputes)
                .history(history)
                .latestUserMessage(latestUserMessage)
                .build();
    }
}
