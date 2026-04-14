package com.transport.mvp.service;

import com.transport.mvp.dto.auth.AuthDtos;

/**
 * Authentication service interface.
 */
public interface AuthService {

    AuthDtos.AuthResponse login(AuthDtos.LoginRequest request);

    AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request);

    AuthDtos.AccountResponse getCurrentUser(String username);
}
