package com.hrmsAssistant.service;

import com.hrmsAssistant.model.Employee;
import com.hrmsAssistant.model.Role;
import com.hrmsAssistant.model.User;
import com.hrmsAssistant.repository.EmployeeRepository;
import com.hrmsAssistant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;
    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    @Transactional
    public void run (String... args){
        if (userRepository.count()>0) return;

        Employee employee = Employee.builder()
                .firstName("System")
                .lastName("Admin")
                .email(adminEmail)
                .department("Human Resources")
                .jobTitle("HR Administrator")
                .hireDate(LocalDate.now())
                .build();

        employee =employeeRepository.save(employee);

        User user = User.builder()
                .employee(employee)
                .email(adminEmail)
                .password(passwordEncoder.encode(adminPassword))
                .role(Role.HR_ADMIN)
                .build();

        userRepository.save(user);
    }
}
