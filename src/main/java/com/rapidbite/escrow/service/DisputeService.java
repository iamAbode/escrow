package com.rapidbite.escrow.service;

import com.rapidbite.escrow.dto.request.RaiseDisputeRequest;
import com.rapidbite.escrow.dto.request.ResolveDisputeRequest;

import java.util.UUID;

public interface DisputeService {
    UUID raiseDispute(UUID orderId, RaiseDisputeRequest request);
    void resolveDispute(UUID disputeId, ResolveDisputeRequest request);
}
