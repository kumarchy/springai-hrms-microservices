package com.hrmsAssistant.controller;

import com.hrmsAssistant.dto.*;
import com.hrmsAssistant.model.EmployeeStatus;
import com.hrmsAssistant.security.AuthenticatedUser;
import com.hrmsAssistant.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/employees")
@RequiredArgsConstructor
public class AdminEmployeeController {
    private final EmployeeService employeeService;

    @PostMapping
    public ResponseEntity<EmployeeResponse> createEmployee(@Valid @RequestBody CreateEmployeeRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.createEmployee(request));
    }

    @GetMapping("/{employeeId}")
    public ResponseEntity<EmployeeResponse> getEmployeeById(@PathVariable String employeeId){
        return ResponseEntity.ok(employeeService.getEmployeeById(employeeId));
    }

    @PutMapping("/{employeeId}")
    public ResponseEntity<EmployeeResponse> updateEmployee(@PathVariable String employeeId,
                                                           @Valid @RequestBody UpdateEmployeeRequest request) {
        return ResponseEntity.ok(employeeService.updateEmployee(employeeId, request));
    }

    @PutMapping("/{employeeId}/manager")
    public ResponseEntity<EmployeeResponse> changeManager(@PathVariable String employeeId,
                                                          @Valid @RequestBody ChangeManagerRequest request){
        return ResponseEntity.ok(employeeService.changeManager(employeeId, request.getManagerId()));
    }

    @DeleteMapping("/{employeeId}/manager")
    public ResponseEntity<EmployeeResponse> removeManager(@PathVariable String employeeId) {
        return ResponseEntity.ok(employeeService.removeManager(employeeId));
    }

    @PutMapping("/{employeeId}/deactivate")
    public ResponseEntity<Void> deactivateEmployee(@PathVariable String employeeId){
        employeeService.deactivateEmployee(employeeId);
        return ResponseEntity.noContent().build();
    }

}

