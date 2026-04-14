package com.chatbot.service;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.UserMessage;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SessionManager {

    private static final int MAX_HISTORY_LENGTH = 50;

    private final ConcurrentHashMap<String, List<ChatMessage>> sessions = new ConcurrentHashMap<>();

    public String createSession() {
        String sessionId = UUID.randomUUID().toString();
        sessions.put(sessionId, Collections.synchronizedList(new ArrayList<>()));
        return sessionId;
    }

    public List<ChatMessage> getHistory(String sessionId) {
        return sessions.computeIfAbsent(sessionId, k -> Collections.synchronizedList(new ArrayList<>()));
    }

    public void addMessage(String sessionId, String role, String content) {
        List<ChatMessage> history = getHistory(sessionId);
        ChatMessage message = switch (role) {
            case "user" -> UserMessage.from(content);
            case "assistant" -> AiMessage.from(content);
            default -> throw new IllegalArgumentException("Unknown role: " + role);
        };
        history.add(message);

        // Trim to last N messages to prevent token overflow
        while (history.size() > MAX_HISTORY_LENGTH) {
            history.removeFirst();
        }
    }
}
