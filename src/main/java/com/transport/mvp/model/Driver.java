package com.transport.mvp.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a verified driver (سائق) in the Palestine Transport system.
 * Drivers must be verified before they can accept ride requests.
 * Links an Account to a Car and a Center.
 */
@Entity
@Table(
    name = "drivers",
    indexes = {
        @Index(name = "idx_driver_account", columnList = "account_id", unique = true),
        @Index(name = "idx_driver_center", columnList = "center_id"),
        @Index(name = "idx_driver_verified", columnList = "verified"),
        @Index(name = "idx_driver_available", columnList = "available")
    }
)
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The user account associated with this driver profile */
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    /** The transport center this driver belongs to */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "center_id", nullable = false)
    @ToString.Exclude
    private Center center;

    /** The vehicle assigned to this driver */
    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "car_id")
    private Car car;

    /** Palestinian driver's license number */
    @Column(length = 50)
    private String licenseNumber;

    /** License expiry date */
    private LocalDate licenseExpiry;

    /** Relative path to the uploaded license file (stored in ./uploads/licenses/) */
    @Column(length = 500)
    private String licenseFilePath;

    /** Whether this driver has been verified by an admin */
    @Column(nullable = false)
    @Builder.Default
    private Boolean verified = false;

    /** Whether the driver is currently available to accept rides */
    @Column(nullable = false)
    @Builder.Default
    private Boolean available = true;

    /** Driver's current geographic location (latitude) */
    private Double latitude;

    /** Driver's current geographic location (longitude) */
    private Double longitude;

    /** Overall rating (0.0 - 5.0) based on passenger reviews */
    @Column(nullable = false)
    @Builder.Default
    private Double rating = 0.0;

    /** Total number of completed rides */
    @Column(nullable = false)
    @Builder.Default
    private Integer totalRides = 0;

    /** Ride requests accepted by this driver */
    @OneToMany(mappedBy = "driver", fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @Builder.Default
    private List<RideRequest> rideRequests = new ArrayList<>();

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
