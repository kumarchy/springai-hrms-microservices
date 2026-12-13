package com.hrmsAssistant.service;

import com.hrmsAssistant.dto.PolicyChatRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.time.Duration;

//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class PolicyRagCallService {
//
//    private final WebClient policyServiceWebClient;
//
//    // Returns the complete answer as one string (a blocking call, which is what a tool needs).
//    public String ask(String question, String conversationId) {
//        try {
//            return policyServiceWebClient.post()
//                    .uri("/api/chat")
//                    .header("conversationId", conversationId)
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .bodyValue(new PolicyChatRequest(question))
//                    .retrieve()
//                    // bodyToMono keeps the text exactly as sent. bodyToFlux(String.class) splits a plain
//                    // text body into lines and drops the line breaks, which flattens the bullet format.
//                    .bodyToMono(String.class)
//                    .block(Duration.ofSeconds(35));
//        } catch (Exception e) {
//            log.error("Policy RAG call failed", e);
//            throw new IllegalStateException("The policy service is not available right now. Please try again later.");
//        }
//    }
//}

//@Service
//@Slf4j
//@RequiredArgsConstructor
//public class PolicyRagCallService {
//    private final WebClient policyServiceWebClient;
//
//    public Flux<String> chat(String message, String conversationId) {
//
//        PolicyChatRequest request = new PolicyChatRequest(message);
//
//        return policyServiceWebClient.post()
//                .uri("/api/chat")
//                .header("conversationId", conversationId)
//                .contentType(MediaType.APPLICATION_JSON)
//                .bodyValue(request)
//                .retrieve()
//                .bodyToFlux(String.class)
//                .doOnError(error ->
//                        log.error("Error calling Policy RAG service: {}", error.getMessage())
//                );
//    }
//}

@Service
@Slf4j
@RequiredArgsConstructor
public class PolicyRagCallService {

    private final WebClient policyServiceWebClient;

    public Flux<String> chat(String message, String conversationId) {
        PolicyChatRequest request = new PolicyChatRequest(message);

        return policyServiceWebClient.post()
                .uri("/api/chat")
                .header("conversationId", conversationId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToFlux(String.class)
                .doOnError(error ->
                        log.error("Error calling Policy RAG service: {}", error.getMessage(), error)
                );
    }
}