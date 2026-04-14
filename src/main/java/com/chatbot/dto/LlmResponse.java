package com.chatbot.dto;

public record LlmResponse( String text,ToolCallRequest toolCall)
{
    public boolean hasToolCall() {
        return toolCall != null;
    }
}
