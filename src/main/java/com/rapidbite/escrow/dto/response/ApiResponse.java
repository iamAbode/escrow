package com.rapidbite.escrow.dto.response;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class ApiResponse<T> {
    Instant timestamp;
    String message;
    T data;
}
