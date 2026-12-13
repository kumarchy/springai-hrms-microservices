package com.hrmsAssistant.dto;

import com.hrmsAssistant.model.LeaveStatus;
import com.hrmsAssistant.model.LeaveType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LeaveRequestResponse {
    private String id;
    private String employeeId;
    private String employeeName;
    private LeaveType leaveType;
    private LocalDate startDate;
    private LocalDate endDate;
    private int days;
    private String reason;
    private LeaveStatus status;
    private String approverName;
    private String decisionComment;
    private LocalDateTime createdAt;
    private LocalDateTime decidedAt;
}
