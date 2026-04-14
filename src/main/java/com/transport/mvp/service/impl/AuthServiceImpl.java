package com.transport.mvp.service.impl;

import com.transport.mvp.config.JwtConfig;
import com.transport.mvp.config.JwtUtil;
import com.transport.mvp.dto.auth.AuthDtos;
import com.transport.mvp.model.Account;
import com.transport.mvp.repository.AccountRepository;
import com.transport.mvp.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Authentication service implementation.
 * Handles login, registration, and current user retrieval.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final AccountRepository accountRepository;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsServiceImpl userDetailsService;
    private final JwtUtil jwtUtil;
    private final JwtConfig jwtConfig;
    private final PasswordEncoder passwordEncoder;
    private final MessageSource messageSource;

    @Override
    @Transactional(readOnly = true)
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        // Authenticate credentials — throws if invalid
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtUtil.generateToken(userDetails);

        Account account = accountRepository.findByUsername(request.username())
                .orElseThrow();

        log.info("User logged in: {}", request.username());
        return AuthDtos.AuthResponse.of(
                token,
                account.getId(),
                account.getUsername(),
                account.getFullName(),
                account.getRole().name(),
                jwtConfig.getExpirationMs()
        );
    }

    @Override
    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        var locale = LocaleContextHolder.getLocale();

        if (accountRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException(
                    messageSource.getMessage("error.username.taken", null, locale));
        }
        if (accountRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException(
                    messageSource.getMessage("error.email.taken", null, locale));
        }

        // Default role is PASSENGER if not provided
        Account.Role role = request.role() != null ? request.role() : Account.Role.ROLE_PASSENGER;

        Account account = Account.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .email(request.email())
                .phone(request.phone())
                .role(role)
                .active(true)
                .build();

        account = accountRepository.save(account);
        log.info("New account registered: {} ({})", request.username(), role);

        // Auto-login after registration
        UserDetails userDetails = userDetailsService.loadUserByUsername(account.getUsername());
        String token = jwtUtil.generateToken(userDetails);

        return AuthDtos.AuthResponse.of(
                token,
                account.getId(),
                account.getUsername(),
                account.getFullName(),
                account.getRole().name(),
                jwtConfig.getExpirationMs()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AuthDtos.AccountResponse getCurrentUser(String username) {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return AuthDtos.AccountResponse.from(account);
    }
}
