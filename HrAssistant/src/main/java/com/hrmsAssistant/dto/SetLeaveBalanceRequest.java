package com.hrmsAssistant.dto;

import com.hrmsAssistant.model.LeaveType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SetLeaveBalanceRequest {
    @NotNull(message = "Leave type is required")
    private LeaveType leaveType;

    @NotNull(message = "Year is required")
    @Min(2000)
    @Max(2100)
    private Integer year;

    @NotNull(message = "Total days is required")
    @Min(value = 0, message = "Total days cannot be negative")
    @Max(value = 365, message = "Total days cannot exceed 365")
    private Integer totalDays;
}
