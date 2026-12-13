package com.hrmsAssistant.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ManagerInfo {
    private String id;
    private String name;
    private String email;
    private String jobTitle;
    private String department;
}
