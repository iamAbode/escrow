package com.rapidbite.escrow.service;

import com.rapidbite.escrow.dto.response.SupportResponse;
import com.rapidbite.escrow.support.SupportContext;

public interface AiSupportService {
    SupportResponse generateReply(SupportContext context);
}
