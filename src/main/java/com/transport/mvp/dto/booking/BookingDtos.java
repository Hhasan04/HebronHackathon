package com.transport.mvp.dto.booking;

import com.transport.mvp.model.Booking;
import com.transport.mvp.model.RideRequest;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Booking and RideRequest-related DTOs as Java records.
 */
public class BookingDtos {

    // ─── Requests ──────────────────────────────────────────────────────────────

    /**
     * Request to create a new ride request.
     */
    public record CreateRideRequest(
            @NotBlank(message = "Pickup location is required")
            String fromLocation,

            @NotBlank(message = "Destination is required")
            String toLocation,

            String pickupAddress,

            @Min(value = 1, message = "Passenger count must be at least 1")
            @Max(value = 8, message = "Passenger count cannot exceed 8")
            Integer passengerCount,

            LocalDateTime scheduledAt,

            String notes
    ) {}

    /**
     * Request to rate a completed booking.
     */
    public record RatingRequest(
            @NotNull(message = "Rating is required")
            @Min(1) @Max(5)
            Integer rating,

            String review
    ) {}

    // ─── Responses ─────────────────────────────────────────────────────────────

    /**
     * Ride request response.
     */
    public record RideRequestResponse(
            Long id,
            String fromLocation,
            String toLocation,
            String pickupAddress,
            Integer passengerCount,
            BigDecimal quotedPrice,
            String status,
            String passengerName,
            String driverName,
            LocalDateTime scheduledAt,
            LocalDateTime acceptedAt,
            LocalDateTime createdAt,
            String notes
    ) {
        public static RideRequestResponse from(RideRequest r) {
            return new RideRequestResponse(
                    r.getId(),
                    r.getFromLocation(),
                    r.getToLocation(),
                    r.getPickupAddress(),
                    r.getPassengerCount(),
                    r.getQuotedPrice(),
                    r.getStatus().name(),
                    r.getPassenger() != null ? r.getPassenger().getFullName() : null,
                    r.getDriver() != null ? r.getDriver().getAccount().getFullName() : null,
                    r.getScheduledAt(),
                    r.getAcceptedAt(),
                    r.getCreatedAt(),
                    r.getNotes()
            );
        }
    }

    /**
     * Booking response.
     */
    public record BookingResponse(
            Long id,
            String bookingReference,
            String fromLocation,
            String toLocation,
            String passengerName,
            String driverName,
            String driverPhone,
            String carPlate,
            String carInfo,
            BigDecimal finalPrice,
            String paymentMethod,
            String status,
            Integer rating,
            String review,
            LocalDateTime createdAt
    ) {
        public static BookingResponse from(Booking b) {
            var ride = b.getRideRequest();
            var car = b.getDriver().getCar();
            return new BookingResponse(
                    b.getId(),
                    b.getBookingReference(),
                    ride.getFromLocation(),
                    ride.getToLocation(),
                    b.getPassenger().getFullName(),
                    b.getDriver().getAccount().getFullName(),
                    b.getDriver().getAccount().getPhone(),
                    car != null ? car.getPlateNumber() : null,
                    car != null ? car.getMake() + " " + car.getModel() + " " + car.getYear() : null,
                    b.getFinalPrice(),
                    b.getPaymentMethod().name(),
                    b.getStatus().name(),
                    b.getRating(),
                    b.getReview(),
                    b.getCreatedAt()
            );
        }
    }

    /**
     * Route price response.
     */
    public record RoutePriceResponse(
            Long id,
            String fromCity,
            String toCity,
            String fromCityEn,
            String toCityEn,
            BigDecimal price,
            Integer estimatedMinutes,
            Double distanceKm
    ) {}
}
