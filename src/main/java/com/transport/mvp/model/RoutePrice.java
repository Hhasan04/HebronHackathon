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
 * Defines the price for a transport route between two cities/locations in Palestine.
 * Prices are stored in Palestinian Shekel (ILS / شيكل).
 */
@Entity
@Table(
    name = "route_prices",
    indexes = {
        @Index(name = "idx_route_from_to", columnList = "fromCity, toCity", unique = true),
        @Index(name = "idx_route_active", columnList = "active")
    }
)
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoutePrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Origin city in Arabic (e.g., رام الله) */
    @Column(nullable = false, length = 100)
    private String fromCity;

    /** Destination city in Arabic (e.g., القدس) */
    @Column(nullable = false, length = 100)
    private String toCity;

    /** Origin city in English */
    @Column(length = 100)
    private String fromCityEn;

    /** Destination city in English */
    @Column(length = 100)
    private String toCityEn;

    /** Price in Israeli New Shekel (ILS) */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /** Estimated travel time in minutes */
    private Integer estimatedMinutes;

    /** Distance in kilometers */
    private Double distanceKm;

    /** Whether this route is currently active */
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
}
