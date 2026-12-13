package com.hrms.policyRAG.controller;

import com.hrms.policyRAG.DTO.ChatRequest;
import com.hrms.policyRAG.service.ChatService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api")
public class ChatController {
    private ChatService chatService;

    public ChatController(ChatService chatService){
        this.chatService = chatService;
    }

    @PostMapping("/chat")
    public Flux<String> chat(
            @RequestBody ChatRequest request,
            @RequestHeader("conversationId") String conversationId
            ){
        return chatService.getChatResponse(request.message, conversationId);
    }
}
