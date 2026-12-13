package com.hrmsAssistant.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssistantService {
    private final ChatClient chatClient;

    public Flux<String> chat(String message, String employeeId, String role, String conversationId){
        String memoryId = memoryId(employeeId, conversationId);

        return chatClient.prompt()
                .user(message)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, memoryId))
                .toolContext(Map.of(
                        "employeeId", employeeId,
                        "role", role,
                        "conversationId", conversationId,
                        "policyConversationId", memoryId,
                        "turnId", UUID.randomUUID().toString()
                ))
                .stream().content();
    }

    private String memoryId(String employeeId, String conversationId) {
        return UUID.nameUUIDFromBytes((employeeId + ":" + conversationId)
                .getBytes(StandardCharsets.UTF_8)).toString();
    }
}
