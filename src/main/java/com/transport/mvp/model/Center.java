package com.transport.mvp.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a transport center (مركز نقل) in Palestine.
 * Centers are the operational hubs from which drivers and vehicles operate.
 */
@Entity
@Table(
    name = "centers",
    indexes = {
        @Index(name = "idx_center_city", columnList = "city"),
        @Index(name = "idx_center_active", columnList = "active")
    }
)
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Center {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Center name in Arabic (e.g., مركز نقل رام الله) */
    @Column(nullable = false, length = 200)
    private String nameAr;

    /** Center name in English */
    @Column(nullable = false, length = 200)
    private String nameEn;

    /** City/region (e.g., رام الله، القدس، غزة) */
    @Column(nullable = false, length = 100)
    private String city;

    /** Full address */
    @Column(length = 500)
    private String address;

    /** Contact phone number */
    @Column(length = 20)
    private String phone;

    /** Whether this center is actively operating */
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    /** Drivers affiliated with this center */
    @OneToMany(mappedBy = "center", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @Builder.Default
    private List<Driver> drivers = new ArrayList<>();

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
}
