package com.hrmsAssistant.controller;

import com.hrmsAssistant.dto.LeaveDecisionRequest;
import com.hrmsAssistant.dto.LeaveRequestResponse;
import com.hrmsAssistant.security.AuthenticatedUser;
import com.hrmsAssistant.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/manager/leave")
public class ManagerLeaveController {
    private final LeaveService leaveService;

    @GetMapping("/pending")
    public ResponseEntity<List<LeaveRequestResponse>> getPending(@AuthenticationPrincipal AuthenticatedUser user){
        return ResponseEntity.ok(leaveService.getPendingForManager(user.getEmployeeId()));
    }

    @PatchMapping("/{requestId}/approve")
    public ResponseEntity<LeaveRequestResponse> approve(@PathVariable String requestId, @Valid @RequestBody(required = false)LeaveDecisionRequest body, @AuthenticationPrincipal AuthenticatedUser user){
        String comment = body == null ? null : body.getComment();

        return ResponseEntity.ok(leaveService.approve(requestId, user.getEmployeeId(), comment));
    }

    @PatchMapping("/{requestId}/reject")
    public ResponseEntity<LeaveRequestResponse> reject(@PathVariable String requestId, @Valid @RequestBody LeaveDecisionRequest body, @AuthenticationPrincipal AuthenticatedUser user){
        return ResponseEntity.ok(leaveService.reject(requestId, user.getEmployeeId(), body.getComment()));
    }
}
