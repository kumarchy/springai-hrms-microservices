package com.hrmsAssistant.controller;

import com.hrmsAssistant.dto.EmployeeResponse;
import com.hrmsAssistant.dto.EmployeeSummary;
import com.hrmsAssistant.dto.ManagerInfo;
import com.hrmsAssistant.security.AuthenticatedUser;
import com.hrmsAssistant.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/manager")
public class ManagerController {
    private final EmployeeService employeeService;

    @GetMapping("/team")
    public ResponseEntity<List<EmployeeSummary>> getTeam(@AuthenticationPrincipal AuthenticatedUser user){
        return ResponseEntity.ok(employeeService.getTeam(user.getEmployeeId()));
    }

    @GetMapping("/team/{id}")
    public ResponseEntity<EmployeeResponse> getTeamMember(@PathVariable String id,
                                                          @AuthenticationPrincipal AuthenticatedUser user){

        return ResponseEntity.ok(employeeService.getTeamMember(id, user.getEmployeeId()));
    }
}
