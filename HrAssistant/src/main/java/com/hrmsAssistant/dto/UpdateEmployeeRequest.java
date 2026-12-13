package com.hrmsAssistant.dto;

import com.hrmsAssistant.model.EmployeeStatus;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateEmployeeRequest {
    @Size(min = 1, max = 100, message = "First name must be 1 to 100 characters")
    private String firstName;

    @Size(min = 1, max = 100, message = "Last name must be 1 to 100 characters")
    private String lastName;

    @Size(max = 100)
    private String department;

    @Size(max = 100)
    private String jobTitle;

    private LocalDate hireDate;
}
