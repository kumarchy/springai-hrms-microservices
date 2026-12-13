package com.hrmsAssistant.repository;

import com.hrmsAssistant.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, String> {
    Boolean existsByEmail(String email);
    List<Employee> findByManagerId(String managerEmpId);
    boolean existsByManagerId(String managerId);
}
