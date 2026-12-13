package com.hrmsAssistant.service;

import com.hrmsAssistant.dto.*;
import com.hrmsAssistant.model.Employee;
import com.hrmsAssistant.model.EmployeeStatus;
import com.hrmsAssistant.model.Role;
import com.hrmsAssistant.model.User;
import com.hrmsAssistant.repository.EmployeeRepository;
import com.hrmsAssistant.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.cglib.core.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.expression.Expression;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;

    @Transactional
    public EmployeeResponse createEmployee(CreateEmployeeRequest request) {
        if (employeeRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already in use");
        }

        Employee.EmployeeBuilder employeeBuilder = Employee.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .department(request.department())
                .jobTitle(request.jobTitle())
                .hireDate(request.hireDate());

        if (request.managerId() != null) {
            Employee manager = employeeRepository.findById(request.managerId())
                    .orElseThrow(() -> new EntityNotFoundException("Manager not found"));
            employeeBuilder.manager(manager);
        }

        Employee employee = employeeRepository.save(employeeBuilder.build());

        Role role = request.role() != null ? request.role() : Role.EMPLOYEE;
        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(role)
                .employee(employee)
                .build();
        userRepository.save(user);

        return toResponse(employee);
    }

    private EmployeeResponse toResponse(Employee e) {
        return new EmployeeResponse(
                e.getId(),
                e.getFirstName(),
                e.getLastName(),
                e.getEmail(),
                e.getDepartment(),
                e.getJobTitle(),
                e.getHireDate(),
                e.getManager() != null ? e.getManager().getId() : null
        );
    }

    @Transactional(readOnly = true)
    public ManagerInfo getManagerOf(String employeeId){
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(()->new EntityNotFoundException("Employee not found"));

        Employee manager = employee.getManager();
        if (manager == null){
            return null;
        }

        return ManagerInfo.builder()
                        .id(manager.getId())
                        .name(manager.getFirstName() +" " + manager.getLastName())
                        .email(manager.getEmail())
                        .jobTitle(manager.getJobTitle())
                        .department(manager.getDepartment())
                .build();


    }

    @Transactional(readOnly = true)
    public EmployeeResponse getProfile(String employeeId){
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found"));

        EmployeeResponse response = new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getJobTitle(),
                employee.getHireDate(),
                employee.getManager() != null
                        ? employee.getManager().getId()
                        : null
        );
        return response;
    }

    @Transactional(readOnly = true)
    public List<EmployeeSummary> getTeam(String managerEmpId){
        List<Employee> employees= employeeRepository.findByManagerId(managerEmpId);
        List<EmployeeSummary> team = new ArrayList<>();

        for (Employee employee : employees){
            EmployeeSummary summary = new EmployeeSummary();
            summary.setId(employee.getId());
            summary.setName(employee.getFirstName() + " " + employee.getLastName());
            summary.setJobTitle(employee.getJobTitle());
            summary.setDepartment(employee.getDepartment());
            team.add(summary);
        }

        return team;
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getTeamMember(String targetId, String callerEmployeeId) {
        Employee target = employeeRepository.findById(targetId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found"));

        boolean isMyReport = target.getManager() != null
                && target.getManager().getId().equals(callerEmployeeId);
        if (!isMyReport) {
            throw new EntityNotFoundException("Employee not found");
        }
        return new EmployeeResponse(
                target.getId(),
                target.getFirstName(),
                target.getLastName(),
                target.getEmail(),
                target.getDepartment(),
                target.getJobTitle(),
                target.getHireDate(),
                target.getManager() != null
                        ? target.getManager().getId()
                        : null
        );
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(String employeeId){
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found"));

        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getJobTitle(),
                employee.getHireDate(),
                employee.getManager() != null
                        ? employee.getManager().getId()
                        : null
        );
    }

    @Transactional
    public EmployeeResponse updateEmployee(String employeeId, UpdateEmployeeRequest request) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found"));

        if (request.getFirstName() != null) employee.setFirstName(request.getFirstName());
        if (request.getLastName() != null)  employee.setLastName(request.getLastName());
        if (request.getDepartment() != null) employee.setDepartment(request.getDepartment());
        if (request.getJobTitle() != null)  employee.setJobTitle(request.getJobTitle());
        if (request.getHireDate() != null)  employee.setHireDate(request.getHireDate());

        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getJobTitle(),
                employee.getHireDate(),
                employee.getManager() != null
                        ? employee.getManager().getId()
                        : null
        );
    }

    @Transactional
    public EmployeeResponse changeManager(String employeeId, String newManagerId){
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found"));

        if (newManagerId.equals(employeeId)) {
            throw new IllegalArgumentException("An employee cannot be their own manager");
        }

        if (employee.getManager() != null && employee.getManager().getId().equals(newManagerId)) {
            return modelMapper.map(employee, EmployeeResponse.class);
        }

        Employee newManager = employeeRepository.findById(newManagerId)
                .orElseThrow(() -> new EntityNotFoundException("Manager not found"));

        if (newManager.getStatus() == EmployeeStatus.TERMINATED) {
            throw new IllegalArgumentException("Cannot assign a terminated employee as manager");
        }

        Set<String> visited = new HashSet<>();
        Employee current = newManager;
        while (current != null) {
            if (current.getId().equals(employeeId)) {
                throw new IllegalArgumentException("Invalid manager: reporting loop");
            }
            if (!visited.add(current.getId())) break;
            current = current.getManager();
        }

        employee.setManager(newManager);

        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getJobTitle(),
                employee.getHireDate(),
                employee.getManager() != null
                        ? employee.getManager().getId()
                        : null
        );
    }

    @Transactional
    public EmployeeResponse removeManager(String employeeId){
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found"));

        employee.setManager(null);
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getJobTitle(),
                employee.getHireDate(),
                employee.getManager() != null
                        ? employee.getManager().getId()
                        : null
        );
    }

    @Transactional
    public void deactivateEmployee(String employeeId){
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found"));

        if (employee.getStatus() == EmployeeStatus.TERMINATED) {
            return;
        }

        if (employeeRepository.existsByManagerId(employeeId)) {
            throw new IllegalStateException(
                    "Employee still has direct reports. Reassign them first.");
        }

        employee.setStatus(EmployeeStatus.TERMINATED);
        userRepository.findById(employeeId).ifPresent(u -> u.setEnabled(false));
    }
}