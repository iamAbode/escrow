package com.rapidbite.escrow.dto.response;

import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.UUID;

@Value
@Builder
public class OrderTimelineResponse {
    UUID orderId;
    List<TimelineEventResponse> events;
}
