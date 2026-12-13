package com.hrmsAssistant.security;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthenticatedUser {
    private String userId;
    private String employeeId;
    private String email;
}
