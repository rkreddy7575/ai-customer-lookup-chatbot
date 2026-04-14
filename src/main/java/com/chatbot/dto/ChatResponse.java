package com.chatbot.dto;

import java.util.List;

public record ChatResponse(
    String response,
    String sessionId,
    List<CustomerDto> customers
) {}
