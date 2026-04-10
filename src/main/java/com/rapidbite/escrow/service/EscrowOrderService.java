package com.rapidbite.escrow.service;

import com.rapidbite.escrow.dto.request.CreateOrderRequest;
import com.rapidbite.escrow.dto.response.CreateOrderResponse;
import com.rapidbite.escrow.dto.response.OrderTimelineResponse;

import java.util.UUID;

public interface EscrowOrderService {
    CreateOrderResponse createOrder(CreateOrderRequest request);
    CreateOrderResponse getOrder(UUID orderId);
    OrderTimelineResponse getTimeline(UUID orderId);
}
