package com.transport.mvp.controller;

import com.transport.mvp.dto.auth.AuthDtos;
import com.transport.mvp.service.AuthService;
import com.transport.mvp.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication controller.
 *
 * <p>Endpoints:
 * <ul>
 *   <li>POST /api/auth/login   — authenticate and get JWT token</li>
 *   <li>POST /api/auth/register — create a new account</li>
 *   <li>GET  /api/auth/me       — get current authenticated user info</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final MessageSource messageSource;

    /**
     * POST /api/auth/login
     * Authenticates the user and returns a JWT token.
     *
     * <p>Supports Accept-Language: ar or en for error messages.
     *
     * @param request login credentials
     * @return JWT token with user details
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthDtos.AuthResponse>> login(
            @Valid @RequestBody AuthDtos.LoginRequest request) {

        AuthDtos.AuthResponse authResponse = authService.login(request);
        String message = messageSource.getMessage(
                "success.login", null, LocaleContextHolder.getLocale());
        return ResponseEntity.ok(ApiResponse.success(authResponse, message));
    }

    /**
     * POST /api/auth/register
     * Registers a new user account (passenger by default).
     *
     * @param request registration details
     * @return JWT token with new user details
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthDtos.AuthResponse>> register(
            @Valid @RequestBody AuthDtos.RegisterRequest request) {

        AuthDtos.AuthResponse authResponse = authService.register(request);
        String message = messageSource.getMessage(
                "success.registration", null, LocaleContextHolder.getLocale());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(authResponse, message));
    }

    /**
     * GET /api/auth/me
     * Returns the currently authenticated user's profile.
     * Requires a valid Bearer token.
     *
     * @param userDetails injected by Spring Security
     * @return current user's account info
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AuthDtos.AccountResponse>> getCurrentUser(
            @AuthenticationPrincipal UserDetails userDetails) {

        AuthDtos.AccountResponse accountResponse = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(accountResponse));
    }
}
