package com.hrmsAssistant.controller;

import com.hrmsAssistant.dto.LoginRequest;
import com.hrmsAssistant.dto.LoginResponse;
import com.hrmsAssistant.dto.UserResponse;
import com.hrmsAssistant.model.User;
import com.hrmsAssistant.security.JwtUtils;
import com.hrmsAssistant.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final ModelMapper modelMapper;
    private final JwtUtils jwtUtils;

//    @PostMapping("/register")
//    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest registerRequest){
//        return ResponseEntity.ok(userService.register(registerRequest));
//    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest){
        try {
            User user = userService.authenticate(loginRequest);
            String employeeId = user.getEmployee() !=null ? user.getEmployee().getId() : null;

            String token = jwtUtils.generateToken(user.getId(), employeeId, user.getEmail(), user.getRole().name());

            return ResponseEntity.ok(new LoginResponse(token, modelMapper.map(user, UserResponse.class)));
        }catch (AuthenticationException e){
            return ResponseEntity.status(401).build();
        }
    }
}
