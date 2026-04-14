package com.transport.mvp.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * Represents a user account in the Palestine Transport system.
 * Supports roles: PASSENGER, DRIVER, CENTER_ADMIN, ADMIN.
 */
@Entity
@Table(
    name = "accounts",
    indexes = {
        @Index(name = "idx_account_username", columnList = "username", unique = true),
        @Index(name = "idx_account_email", columnList = "email", unique = true),
        @Index(name = "idx_account_role", columnList = "role")
    }
)
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Unique login username (Arabic or Latin characters supported) */
    @Column(nullable = false, unique = true, length = 100)
    private String username;

    /** BCrypt hashed password */
    @Column(nullable = false)
    private String password;

    /** Full name — supports Arabic and Latin characters */
    @Column(nullable = false, length = 200)
    private String fullName;

    @Column(nullable = false, unique = true, length = 200)
    private String email;

    /** Palestinian phone number format */
    @Column(length = 20)
    private String phone;

    /** User role determines access level */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    /** Soft delete / account status flag */
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    // ─── JPA Auditing ──────────────────────────────────────────────────────────

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @CreatedBy
    @Column(updatable = false, length = 100)
    private String createdBy;

    @LastModifiedBy
    @Column(length = 100)
    private String updatedBy;

    // ─── Role Enum ─────────────────────────────────────────────────────────────

    public enum Role {
        ROLE_PASSENGER,      // راكب - regular passenger
        ROLE_DRIVER,         // سائق - transport driver
        ROLE_CENTER_ADMIN,   // مدير مركز - transport center administrator
        ROLE_ADMIN           // مدير النظام - system administrator
    }

    /**
     * Returns Spring Security authorities from this account's role.
     */
    public Collection<? extends org.springframework.security.core.GrantedAuthority> getAuthorities() {
        return List.of(() -> role.name());
    }
}
