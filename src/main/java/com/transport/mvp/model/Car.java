package com.transport.mvp.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Represents a vehicle (سيارة) registered in the Palestine Transport system.
 * Each car is associated with one driver.
 */
@Entity
@Table(
    name = "cars",
    indexes = {
        @Index(name = "idx_car_plate", columnList = "plateNumber", unique = true),
        @Index(name = "idx_car_driver", columnList = "driver_id")
    }
)
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Palestinian license plate number (e.g., 34-501-90) */
    @Column(nullable = false, unique = true, length = 20)
    private String plateNumber;

    /** Vehicle make/brand (e.g., Toyota, Hyundai) */
    @Column(nullable = false, length = 100)
    private String make;

    /** Vehicle model (e.g., Camry, Elantra) */
    @Column(nullable = false, length = 100)
    private String model;

    /** Manufacturing year */
    @Column(nullable = false)
    private Integer year;

    /** Seat capacity (excluding driver) */
    @Column(nullable = false)
    @Builder.Default
    private Integer capacity = 4;

    /** Color of the vehicle */
    @Column(length = 50)
    private String color;

    /** Vehicle type for categorization */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private CarType type = CarType.SEDAN;

    /** One driver owns this car */
    @OneToOne(mappedBy = "car", fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Driver driver;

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

    // ─── Car Type Enum ─────────────────────────────────────────────────────────

    public enum CarType {
        SEDAN,    // سيدان
        VAN,      // فان
        MINIBUS,  // ميني باص
        BUS       // باص
    }
}
