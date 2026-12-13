package com.hrmsAssistant.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EmployeeSummary {
    private String id;
    private String name;        // firstName + " " + lastName
    private String jobTitle;
    private String department;
}
