package com.chatbot.service;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.UserMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SessionManagerTest {

    private SessionManager sessionManager;

    @BeforeEach
    void setUp() {
        sessionManager = new SessionManager();
    }

    @Test
    void createSession_returnsUniqueSessionIds() {
        String id1 = sessionManager.createSession();
        String id2 = sessionManager.createSession();

        assertThat(id1).isNotNull().isNotBlank();
        assertThat(id2).isNotNull().isNotBlank();
        assertThat(id1).isNotEqualTo(id2);
    }

    @Test
    void getHistory_autoCreatesSessionIfNotExists() {
        List<ChatMessage> history = sessionManager.getHistory("nonexistent-session");

        assertThat(history).isNotNull().isEmpty();
    }

    @Test
    void addMessage_userRole_storesUserMessage() {
        String sessionId = sessionManager.createSession();

        sessionManager.addMessage(sessionId, "user", "Hello");

        List<ChatMessage> history = sessionManager.getHistory(sessionId);
        assertThat(history).hasSize(1);
        assertThat(history.getFirst()).isInstanceOf(UserMessage.class);
        assertThat(((UserMessage) history.getFirst()).singleText()).isEqualTo("Hello");
    }

    @Test
    void addMessage_assistantRole_storesAiMessage() {
        String sessionId = sessionManager.createSession();

        sessionManager.addMessage(sessionId, "assistant", "Hi there!");

        List<ChatMessage> history = sessionManager.getHistory(sessionId);
        assertThat(history).hasSize(1);
        assertThat(history.getFirst()).isInstanceOf(AiMessage.class);
        assertThat(((AiMessage) history.getFirst()).text()).isEqualTo("Hi there!");
    }

    @Test
    void addMessage_preservesOrder() {
        String sessionId = sessionManager.createSession();

        sessionManager.addMessage(sessionId, "user", "Question 1");
        sessionManager.addMessage(sessionId, "assistant", "Answer 1");
        sessionManager.addMessage(sessionId, "user", "Question 2");

        List<ChatMessage> history = sessionManager.getHistory(sessionId);
        assertThat(history).hasSize(3);
        assertThat(history.get(0)).isInstanceOf(UserMessage.class);
        assertThat(history.get(1)).isInstanceOf(AiMessage.class);
        assertThat(history.get(2)).isInstanceOf(UserMessage.class);
    }

    @Test
    void addMessage_unknownRole_throwsException() {
        String sessionId = sessionManager.createSession();

        assertThatThrownBy(() -> sessionManager.addMessage(sessionId, "system", "test"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unknown role");
    }

    @Test
    void addMessage_trimsHistoryWhenExceedingMaxLength() {
        String sessionId = sessionManager.createSession();

        // Add 55 messages (exceeds MAX_HISTORY_LENGTH of 50)
        for (int i = 0; i < 55; i++) {
            sessionManager.addMessage(sessionId, "user", "Message " + i);
        }

        List<ChatMessage> history = sessionManager.getHistory(sessionId);
        assertThat(history).hasSize(50);
        // First message should be "Message 5" (oldest 5 trimmed)
        assertThat(((UserMessage) history.getFirst()).singleText()).isEqualTo("Message 5");
        assertThat(((UserMessage) history.getLast()).singleText()).isEqualTo("Message 54");
    }
}
