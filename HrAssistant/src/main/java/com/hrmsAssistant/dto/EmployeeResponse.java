package com.hrmsAssistant.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

public record EmployeeResponse(
        String id,
        String firstName,
        String lastName,
        String email,
        String department,
        String jobTitle,
        LocalDate hireDate,
        String managerId
//        String managerName,
//        boolean loginCreated
) {
}
