package com.rapidbite.escrow.service;

import com.rapidbite.escrow.dto.response.SupportResponse;
import com.rapidbite.escrow.support.SupportContext;

public interface EscalationPolicyService {
    SupportResponse applyEscalationPolicy(SupportResponse aiResponse, SupportContext context);
}
