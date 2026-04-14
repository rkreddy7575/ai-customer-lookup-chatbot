package com.chatbot.service;

import com.chatbot.dto.ChatResponse;
import com.chatbot.dto.CustomerDto;
import com.chatbot.dto.LlmResponse;
import com.chatbot.model.CustomerRecord;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.agent.tool.ToolSpecifications;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatOrchestrationService {

    private static final Logger log = LoggerFactory.getLogger(ChatOrchestrationService.class);

    private final SessionManager sessionManager;
    private final LlmService llmService;
    private final ToolRouter toolRouter;
    private final List<ToolSpecification> toolSpecifications;

    public ChatOrchestrationService(SessionManager sessionManager,
                                    LlmService llmService,
                                    ToolRouter toolRouter,
                                    LookupService lookupService) {
        this.sessionManager = sessionManager;
        this.llmService = llmService;
        this.toolRouter = toolRouter;
        this.toolSpecifications = ToolSpecifications.toolSpecificationsFrom(
                new CustomerLookupTools(lookupService));
    }

    public ChatResponse processMessage(String message, String sessionId) {
        // Get or create session
        if (sessionId == null || sessionId.isBlank()) {
            sessionId = sessionManager.createSession();
        }

        // Add user message to session history
        sessionManager.addMessage(sessionId, "user", message);

        // Build message list: system prompt + history
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(SystemMessage.from(LlmService.SYSTEM_PROMPT));
        messages.addAll(sessionManager.getHistory(sessionId));

        // Call LLM
        LlmResponse llmResponse = llmService.chat(messages, toolSpecifications);

        List<CustomerRecord> customerRecords = List.of();

        // If tool call, execute and call LLM again
        if (llmResponse.hasToolCall()) {
            var toolCall = llmResponse.toolCall();
            log.info("LLM requested tool call: {} with args: {}", toolCall.name(), toolCall.arguments());

            customerRecords = toolRouter.execute(toolCall.name(), toolCall.arguments());

            messages.add(UserMessage.from("Tool '" + toolCall.name() + "' returned: " + customerRecords.toString()));

            llmResponse = llmService.chat(messages, List.of());
        }

        String responseText = llmResponse.text();
        if (responseText == null || responseText.isBlank()) {
            if (!customerRecords.isEmpty()) {
                responseText = "I found " + customerRecords.size() + " customer(s) matching your search.";
            } else {
                responseText = "I couldn't find any customers matching your search.";
            }
        }

        // Add assistant response to session history
        sessionManager.addMessage(sessionId, "assistant", responseText);

        // Build customer DTOs
        List<CustomerDto> customerDtos = customerRecords.stream()
                .map(CustomerDto::from)
                .toList();

        return new ChatResponse(responseText, sessionId, customerDtos);
    }
}
