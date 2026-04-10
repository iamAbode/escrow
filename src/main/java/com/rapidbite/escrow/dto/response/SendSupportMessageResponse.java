package com.rapidbite.escrow.dto.response;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SendSupportMessageResponse {
    SupportMessageResponse userMessage;
    SupportMessageResponse assistantMessage;
    SupportResponse support;
}
