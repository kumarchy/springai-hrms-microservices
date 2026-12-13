package com.hrmsAssistant.dto;

import com.hrmsAssistant.model.LeaveType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LeaveBalanceResponse {
    private LeaveType leaveType;
    private int year;
    private int totalDays;
    private int usedDays;
    private int remainingDays;
}
