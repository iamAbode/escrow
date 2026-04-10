package com.rapidbite.escrow.service;

import com.rapidbite.escrow.dto.request.RefundRequest;

import java.util.UUID;

public interface RefundService {
    UUID refund(UUID orderId, RefundRequest request);
}
