package com.hrmsAssistant.service;

import com.hrmsAssistant.dto.ChangePasswordRequest;
import com.hrmsAssistant.dto.EmployeeResponse;
import com.hrmsAssistant.dto.LoginRequest;
import com.hrmsAssistant.dto.UserResponse;
import com.hrmsAssistant.model.Employee;
import com.hrmsAssistant.model.EmployeeStatus;
import com.hrmsAssistant.model.Role;
import com.hrmsAssistant.model.User;
import com.hrmsAssistant.repository.UserRepository;
import com.hrmsAssistant.security.JwtUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    public User authenticate(LoginRequest loginRequest){
        User user = userRepository.findByEmail(loginRequest.getEmail());
        if (user == null) {
            throw new BadCredentialsException("Invalid credentials");
        }

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())){
            throw new BadCredentialsException("Invalid credentials");
        }

        if (!user.isEnabled()
                || user.getEmployee().getStatus() == EmployeeStatus.TERMINATED) {
            throw new DisabledException("Account is disabled");
        }

        return user;
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request, String userId){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())){
            throw new IllegalArgumentException("Old password is incorrect");
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())){
            throw new IllegalArgumentException("New password must be different from the old password");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
    }
}
