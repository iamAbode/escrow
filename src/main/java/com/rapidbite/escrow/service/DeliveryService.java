package com.rapidbite.escrow.service;

import com.rapidbite.escrow.dto.request.ConfirmDeliveryRequest;
import com.rapidbite.escrow.dto.request.ReleaseFundsRequest;

import java.util.UUID;

public interface DeliveryService {
    void confirmDelivery(UUID orderId, ConfirmDeliveryRequest request);
    void releaseFunds(UUID orderId, ReleaseFundsRequest request);
}
