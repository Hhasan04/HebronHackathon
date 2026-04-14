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
 * Represents a confirmed booking (حجز) in the Palestine Transport system.
 * A booking is created when a driver accepts a ride request.
 */
@Entity
@Table(
    name = "bookings",
    indexes = {
        @Index(name = "idx_booking_passenger", columnList = "passenger_id"),
        @Index(name = "idx_booking_driver", columnList = "driver_id"),
        @Index(name = "idx_booking_status", columnList = "status"),
        @Index(name = "idx_booking_ref", columnList = "bookingReference", unique = true)
    }
)
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Human-readable booking reference (e.g., PT-2024-00001) */
    @Column(nullable = false, unique = true, length = 30)
    private String bookingReference;

    /** The ride request that originated this booking */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ride_request_id", nullable = false)
    @ToString.Exclude
    private RideRequest rideRequest;

    /** Passenger for quick lookups */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "passenger_id", nullable = false)
    @ToString.Exclude
    private Account passenger;

    /** Driver assigned to this booking */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", nullable = false)
    @ToString.Exclude
    private Driver driver;

    /** Final price charged (ILS) */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal finalPrice;

    /** Payment method used */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private PaymentMethod paymentMethod = PaymentMethod.CASH;

    /** Current status of the booking */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private BookingStatus status = BookingStatus.CONFIRMED;

    /** Optional passenger rating for the driver (1-5) */
    private Integer rating;

    /** Optional review text (Arabic/English) */
    @Column(length = 1000)
    private String review;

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

    // ─── Enums ─────────────────────────────────────────────────────────────────

    public enum BookingStatus {
        CONFIRMED,   // مؤكد
        COMPLETED,   // مكتمل
        CANCELLED    // ملغي
    }

    public enum PaymentMethod {
        CASH,        // نقد
        CARD,        // بطاقة
        TRANSFER     // تحويل
    }
}
