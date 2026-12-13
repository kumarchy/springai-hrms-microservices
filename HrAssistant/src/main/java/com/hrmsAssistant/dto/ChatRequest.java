package com.hrmsAssistant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatRequest {
    @NotBlank(message = "Message is required")
    @Size(max = 2000, message = "Message must be at most 2000 characters")
    private String message;

    @NotBlank(message = "conversationId is required")
    @Pattern(regexp = "^[A-Za-z0-9_-]{1,64}$", message = "conversationId may contain letters, digits, - and _ (max 64)")
    private String conversationId;
}
