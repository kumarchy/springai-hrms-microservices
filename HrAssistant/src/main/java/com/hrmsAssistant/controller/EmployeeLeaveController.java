package com.hrmsAssistant.controller;

import com.hrmsAssistant.dto.ApplyLeaveRequest;
import com.hrmsAssistant.dto.LeaveBalanceResponse;
import com.hrmsAssistant.dto.LeaveRequestResponse;
import com.hrmsAssistant.security.AuthenticatedUser;
import com.hrmsAssistant.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/employee/leave")
public class EmployeeLeaveController {
    private final LeaveService leaveService;

    @GetMapping("/balance")
    public ResponseEntity<List<LeaveBalanceResponse>> getMyBalance(@AuthenticationPrincipal AuthenticatedUser user){
        return ResponseEntity.ok(leaveService.getMyBalance(user.getEmployeeId()));
    }

    @PostMapping("/requests")
    public ResponseEntity<LeaveRequestResponse> applyForLeave(@Valid @RequestBody ApplyLeaveRequest request, @AuthenticationPrincipal AuthenticatedUser user){
        return ResponseEntity.status(HttpStatus.CREATED).body(leaveService.applyForLeave(user.getEmployeeId(), request));
    }

    @GetMapping("/requests")
    public ResponseEntity<List<LeaveRequestResponse>> getMyRequests(@AuthenticationPrincipal AuthenticatedUser user){
        return ResponseEntity.ok(leaveService.getMyRequest(user.getEmployeeId()));
    }

    @PatchMapping("/requests/{requestId}/cancel")
    public ResponseEntity<LeaveRequestResponse>
    cancelMyRequest(@PathVariable String requestId, @AuthenticationPrincipal AuthenticatedUser user){
        return ResponseEntity.ok(leaveService.cancelMyRequest(requestId, user
                .getEmployeeId()));
    }
}
