package com.rapidbite.escrow.dto.response;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class TimelineEventResponse {
    Instant timestamp;
    String type;
    String action;
    String details;
}
