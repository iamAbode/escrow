package com.rapidbite.escrow.support;

import com.rapidbite.escrow.entity.Dispute;
import com.rapidbite.escrow.entity.EscrowOrder;
import com.rapidbite.escrow.entity.EscrowTransaction;
import com.rapidbite.escrow.entity.SupportMessage;
import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class SupportContext {
    EscrowOrder order;
    List<EscrowTransaction> transactions;
    List<Dispute> disputes;
    List<SupportMessage> history;
    String latestUserMessage;
}
