package com.transport.mvp.dto.auth;

import com.transport.mvp.model.Account;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Auth-related DTOs as Java records.
 * Records are immutable and automatically generate equals, hashCode, toString, and accessors.
 */
public class AuthDtos {

    // ─── Requests ──────────────────────────────────────────────────────────────

    /**
     * Login request DTO.
     */
    public record LoginRequest(
            @NotBlank(message = "Username is required")
            String username,

            @NotBlank(message = "Password is required")
            String password
    ) {}

    /**
     * Registration request DTO.
     */
    public record RegisterRequest(
            @NotBlank(message = "Username is required")
            @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
            String username,

            @NotBlank(message = "Password is required")
            @Size(min = 6, message = "Password must be at least 6 characters")
            String password,

            @NotBlank(message = "Full name is required")
            String fullName,

            @NotBlank(message = "Email is required")
            @Email(message = "Invalid email format")
            String email,

            String phone,

            Account.Role role
    ) {}

    // ─── Responses ─────────────────────────────────────────────────────────────

    /**
     * Authentication response containing the JWT token and user info.
     */
    public record AuthResponse(
            String token,
            String tokenType,
            Long userId,
            String username,
            String fullName,
            String role,
            long expiresIn
    ) {
        /** Convenience factory method */
        public static AuthResponse of(String token, Long userId, String username,
                                      String fullName, String role, long expiresIn) {
            return new AuthResponse(token, "Bearer", userId, username, fullName, role, expiresIn);
        }
    }

    /**
     * Basic account info response.
     */
    public record AccountResponse(
            Long id,
            String username,
            String fullName,
            String email,
            String phone,
            String role,
            Boolean active
    ) {
        public static AccountResponse from(com.transport.mvp.model.Account account) {
            return new AccountResponse(
                    account.getId(),
                    account.getUsername(),
                    account.getFullName(),
                    account.getEmail(),
                    account.getPhone(),
                    account.getRole().name(),
                    account.getActive()
            );
        }
    }
}
