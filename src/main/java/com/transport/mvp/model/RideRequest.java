package com.transport.mvp.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a ride request (طلب رحلة) created by a passenger.
 * A ride request can be picked up by an available, verified driver.
 */
@Entity
@Table(
    name = "ride_requests",
    indexes = {
        @Index(name = "idx_ride_passenger", columnList = "passenger_id"),
        @Index(name = "idx_ride_driver", columnList = "driver_id"),
        @Index(name = "idx_ride_status", columnList = "status"),
        @Index(name = "idx_ride_created", columnList = "createdAt")
    }
)
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RideRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The passenger who requested the ride */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "passenger_id", nullable = false)
    @ToString.Exclude
    private Account passenger;

    /** The driver who accepted this ride request (null until accepted) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id")
    @ToString.Exclude
    private Driver driver;

    /** Pickup location city (e.g., رام الله) */
    @Column(nullable = false, length = 200)
    private String fromLocation;

    /** Destination city (e.g., القدس) */
    @Column(nullable = false, length = 200)
    private String toLocation;

    /** Pickup address details */
    @Column(length = 500)
    private String pickupAddress;

    /** Number of passengers */
    @Column(nullable = false)
    @Builder.Default
    private Integer passengerCount = 1;

    /** Quoted price from RoutePrice (ILS) */
    @Column(precision = 10, scale = 2)
    private BigDecimal quotedPrice;

    /** Current status of the ride request */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Status status = Status.PENDING;

    /** Requested pickup time */
    private LocalDateTime scheduledAt;

    /** Time the driver accepted the request */
    private LocalDateTime acceptedAt;

    /** Time the ride was completed */
    private LocalDateTime completedAt;

    /** Optional notes from the passenger (Arabic/English supported) */
    @Column(length = 1000)
    private String notes;

    /** Associated booking if confirmed */
    @OneToOne(mappedBy = "rideRequest", fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Booking booking;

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

    // ─── Status Enum ───────────────────────────────────────────────────────────

    public enum Status {
        PENDING,    // معلق - waiting for driver
        ACCEPTED,   // مقبول - driver accepted
        IN_PROGRESS,// جاري - ride in progress
        COMPLETED,  // مكتمل - ride finished
        CANCELLED   // ملغي - cancelled
    }
}
