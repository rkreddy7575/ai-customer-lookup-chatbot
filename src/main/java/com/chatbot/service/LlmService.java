package com.chatbot.service;

import com.chatbot.dto.LlmResponse;
import com.chatbot.dto.ToolCallRequest;
import com.chatbot.exception.LlmServiceException;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LlmService {

    private static final Logger log = LoggerFactory.getLogger(LlmService.class);

    public static final String SYSTEM_PROMPT = """
            You are a customer lookup assistant. Your sole purpose is to help users find customer \
            information from the database.

            Rules:
            - Only assist with customer lookups. If the user asks about anything else, politely \
            explain that you can only help with customer lookups.
            - Always use the provided tools to query customer data. Never fabricate or invent \
            customer information.
            - If the user's request is unclear or missing search parameters, ask them to clarify \
            by providing a customer name, email address, or customer ID.
            - When displaying results, format them in a clear and readable way.
            - If no results are found, inform the user and suggest they try a different search term.
            """;

    private final OpenAiChatModel chatModel;

    public LlmService(OpenAiChatModel chatModel) {
        this.chatModel = chatModel;
        log.info("LlmService initialized with OpenAiChatModel (Groq)");
    }

    public LlmResponse chat(List<ChatMessage> messages, List<ToolSpecification> tools) {
        try {
            log.debug("Sending chat request with {} messages and {} tools", messages.size(), tools != null ? tools.size() : 0);
            
            ChatRequest.Builder requestBuilder = ChatRequest.builder()
                    .messages(messages);

            if (tools != null && !tools.isEmpty()) {
                requestBuilder.toolSpecifications(tools);
            }

            ChatRequest chatRequest = requestBuilder.build();
            log.debug("ChatRequest built successfully, calling Groq...");
            
            ChatResponse response = chatModel.chat(chatRequest);
            log.debug("Received response from Groq");
            
            AiMessage aiMessage = response.aiMessage();

            if (aiMessage.hasToolExecutionRequests()) {
                var toolRequest = aiMessage.toolExecutionRequests().getFirst();
                Map<String, Object> arguments = parseArguments(toolRequest.arguments());
                return new LlmResponse(null, new ToolCallRequest(toolRequest.name(), arguments));
            }

            return new LlmResponse(aiMessage.text(), null);
        } catch (Exception e) {
            log.error("LLM service error: {}", e.getMessage(), e);
            throw new LlmServiceException("Failed to communicate with LLM", e);
        }
    }

    private Map<String, Object> parseArguments(String argumentsJson) {
        if (argumentsJson == null || argumentsJson.isBlank()) {
            return Map.of();
        }
        // LangChain4j returns arguments as a JSON string; parse manually for POC
        Map<String, Object> result = new HashMap<>();
        String trimmed = argumentsJson.trim();
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            trimmed = trimmed.substring(1, trimmed.length() - 1).trim();
            if (!trimmed.isEmpty()) {
                String[] pairs = trimmed.split(",");
                for (String pair : pairs) {
                    String[] keyValue = pair.split(":", 2);
                    if (keyValue.length == 2) {
                        String key = keyValue[0].trim().replaceAll("^\"|\"$", "");
                        String value = keyValue[1].trim().replaceAll("^\"|\"$", "");
                        // Try to parse as integer
                        try {
                            result.put(key, Integer.parseInt(value));
                        } catch (NumberFormatException e) {
                            result.put(key, value);
                        }
                    }
                }
            }
        }
        return result;
    }
}
