//package com.hrmsAssistant.controller;
//
//import com.hrmsAssistant.dto.PolicyChatRequest;
//import com.hrmsAssistant.service.PolicyRagCallService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.MediaType;
//import org.springframework.web.bind.annotation.*;
//import reactor.core.publisher.Flux;
//
//@RestController
//@RequestMapping("/api/policy")
//@RequiredArgsConstructor
//public class PolicyChatController {
//
//    private final PolicyRagCallService policyRagCallService;
//
//    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
//    public Flux<String> chat(
//            @RequestBody PolicyChatRequest request,
//            @RequestHeader("conversationId") String conversationId
//    ) {
//        return policyRagCallService.chat(
//                request.getMessage(),
//                conversationId
//        );
//    }
//}