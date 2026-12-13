package com.hrmsAssistant.controller;

import com.hrmsAssistant.dto.ChatRequest;
import com.hrmsAssistant.security.AuthenticatedUser;
import com.hrmsAssistant.service.AssistantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/employee/chat")
public class AssistantController {

    private final AssistantService assistantService;

    @PostMapping
    public Flux<String> chat(@Valid @RequestBody ChatRequest request, @AuthenticationPrincipal AuthenticatedUser user, Authentication authentication){
        return assistantService.chat(
                request.getMessage(),
                user.getEmployeeId(),
                highestRole(authentication),
                request.getConversationId()
        );
    }

    private String highestRole(Authentication authentication){
        Set<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        if (roles.contains("ROLE_HR_ADMIN")) return "HR_ADMIN";
        if (roles.contains("ROLE_MANAGER")) return "MANAGER";
        return "EMPLOYEE";
    }
}
