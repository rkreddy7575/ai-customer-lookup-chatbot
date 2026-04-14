package com.chatbot.dto;

import java.util.Map;

public record ToolCallRequest(String name,Map<String, Object> arguments)
{

}
