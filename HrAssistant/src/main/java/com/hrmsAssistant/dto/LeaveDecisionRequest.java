package com.hrmsAssistant.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LeaveDecisionRequest {
    @Size(max = 500, message = "Comment must be at most 500 characters")
    private String comment;
}
