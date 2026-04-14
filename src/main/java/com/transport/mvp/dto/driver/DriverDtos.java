package com.transport.mvp.dto.driver;

import com.transport.mvp.model.Car;
import com.transport.mvp.model.Driver;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Driver-related DTOs as Java records.
 */
public class DriverDtos {

    // ─── Requests ──────────────────────────────────────────────────────────────

    /**
     * Request to register a new driver profile.
     * License file is uploaded separately via multipart.
     */
    public record RegisterDriverRequest(
            @NotNull(message = "Center ID is required")
            Long centerId,

            @NotBlank(message = "License number is required")
            String licenseNumber,

            @NotNull(message = "License expiry date is required")
            @Future(message = "License must not be expired")
            LocalDate licenseExpiry,

            // Car details
            @NotBlank(message = "Plate number is required")
            String plateNumber,

            @NotBlank(message = "Vehicle make is required")
            String make,

            @NotBlank(message = "Vehicle model is required")
            String model,

            @NotNull(message = "Vehicle year is required")
            @Min(value = 1990) @Max(value = 2030)
            Integer year,

            @NotNull(message = "Vehicle capacity is required")
            @Min(1) @Max(20)
            Integer capacity,

            String color,

            Car.CarType carType
    ) {}

    /**
     * Request to update driver availability.
     */
    public record UpdateAvailabilityRequest(
            @NotNull
            Boolean available,
            Double latitude,
            Double longitude
    ) {}

    // ─── Responses ─────────────────────────────────────────────────────────────

    /**
     * Driver profile response.
     */
    public record DriverResponse(
            Long id,
            Long accountId,
            String fullName,
            String phone,
            String centerName,
            String licenseNumber,
            LocalDate licenseExpiry,
            String licenseFileUrl,
            Boolean verified,
            Boolean available,
            Double rating,
            Integer totalRides,
            CarResponse car,
            LocalDateTime createdAt
    ) {
        public static DriverResponse from(Driver d, String baseUrl) {
            String licenseUrl = d.getLicenseFilePath() != null
                    ? baseUrl + "/uploads/licenses/" + d.getLicenseFilePath()
                    : null;
            return new DriverResponse(
                    d.getId(),
                    d.getAccount().getId(),
                    d.getAccount().getFullName(),
                    d.getAccount().getPhone(),
                    d.getCenter().getNameAr(),
                    d.getLicenseNumber(),
                    d.getLicenseExpiry(),
                    licenseUrl,
                    d.getVerified(),
                    d.getAvailable(),
                    d.getRating(),
                    d.getTotalRides(),
                    d.getCar() != null ? CarResponse.from(d.getCar()) : null,
                    d.getCreatedAt()
            );
        }
    }

    /**
     * Car info nested in driver response.
     */
    public record CarResponse(
            Long id,
            String plateNumber,
            String make,
            String model,
            Integer year,
            Integer capacity,
            String color,
            String type
    ) {
        public static CarResponse from(Car car) {
            return new CarResponse(
                    car.getId(),
                    car.getPlateNumber(),
                    car.getMake(),
                    car.getModel(),
                    car.getYear(),
                    car.getCapacity(),
                    car.getColor(),
                    car.getType() != null ? car.getType().name() : null
            );
        }
    }

    /**
     * Center response.
     */
    public record CenterResponse(
            Long id,
            String nameAr,
            String nameEn,
            String city,
            String address,
            String phone,
            Boolean active
    ) {}
}
