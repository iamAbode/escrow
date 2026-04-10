package com.rapidbite.escrow.service;

import com.rapidbite.escrow.entity.SupportSession;
import com.rapidbite.escrow.support.SupportContext;

public interface SupportContextAssembler {
    SupportContext assemble(SupportSession session, String latestUserMessage);
}
