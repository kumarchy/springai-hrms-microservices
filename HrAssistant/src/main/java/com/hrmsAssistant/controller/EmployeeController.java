package com.hrmsAssistant.controller;

import com.hrmsAssistant.dto.*;
import com.hrmsAssistant.security.AuthenticatedUser;
import com.hrmsAssistant.service.EmployeeService;
import com.hrmsAssistant.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employee")
@RequiredArgsConstructor
public class EmployeeController {
    private final EmployeeService employeeService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<EmployeeResponse> getProfile(@AuthenticationPrincipal AuthenticatedUser user){
        return ResponseEntity.ok(employeeService.getProfile(user.getEmployeeId()));
    }

    @GetMapping("/manager")
    public ResponseEntity<ManagerInfo> getManager(@AuthenticationPrincipal AuthenticatedUser user) {
        ManagerInfo managerInfo = employeeService.getManagerOf(user.getEmployeeId());

        if (managerInfo == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(managerInfo);
    }

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request, @AuthenticationPrincipal AuthenticatedUser user){
        userService.changePassword(request, user.getEmployeeId());
        return ResponseEntity.noContent().build();
    }
}
