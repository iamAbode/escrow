package com.rapidbite.escrow.service;

import com.rapidbite.escrow.dto.request.FundEscrowRequest;
import com.rapidbite.escrow.dto.response.GeneratePaymentLinkResponse;

import java.util.UUID;

public interface PaymentService {
    GeneratePaymentLinkResponse generatePaymentLink(UUID orderId);
    void fundEscrow(UUID orderId, FundEscrowRequest request);
}
