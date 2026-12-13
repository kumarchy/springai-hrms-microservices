package com.hrmsAssistant.controller;

import com.hrmsAssistant.dto.LeaveBalanceResponse;
import com.hrmsAssistant.dto.SetLeaveBalanceRequest;
import com.hrmsAssistant.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/leave")
public class AdminLeaveController {
    private final LeaveService leaveService;

        @PutMapping("/balance/{employeeId}")
        public ResponseEntity<LeaveBalanceResponse> setBalance(@PathVariable String employeeId, @Valid @RequestBody SetLeaveBalanceRequest request){
            return ResponseEntity.ok(leaveService.setBalance(employeeId, request));
        }
}
