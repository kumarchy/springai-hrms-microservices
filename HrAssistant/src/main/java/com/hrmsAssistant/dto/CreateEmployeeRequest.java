package com.hrmsAssistant.dto;

import com.hrmsAssistant.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateEmployeeRequest(
        @NotBlank
        String firstName,

        @NotBlank
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid Email")
        String email,

        String department,
        String jobTitle,
        String managerId, // optional: null for top of hierarchy

        LocalDate hireDate,

        Role role,// optional, defaults to EMPLOYEE

        @Size(min = 8, message = "Password must be at least 8 characters")
        String password
) {
}
