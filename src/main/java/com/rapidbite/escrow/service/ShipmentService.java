package com.rapidbite.escrow.service;

import com.rapidbite.escrow.dto.request.ShipOrderRequest;

import java.util.UUID;

public interface ShipmentService {
    void shipOrder(UUID orderId, ShipOrderRequest request);
}
