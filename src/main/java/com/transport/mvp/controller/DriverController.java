package com.transport.mvp.controller;

import com.transport.mvp.dto.driver.DriverDtos;
import com.transport.mvp.service.DriverService;
import com.transport.mvp.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Driver management controller.
 *
 * <p>Endpoints:
 * <ul>
 *   <li>POST   /api/drivers/register        — register driver profile (DRIVER)</li>
 *   <li>POST   /api/drivers/license/upload  — upload license file (DRIVER)</li>
 *   <li>GET    /api/drivers/me              — get own driver profile (DRIVER)</li>
 *   <li>GET    /api/drivers/{id}            — get driver by ID (authenticated)</li>
 *   <li>GET    /api/drivers                 — list all drivers (ADMIN)</li>
 *   <li>GET    /api/drivers/verified        — list verified drivers (authenticated)</li>
 *   <li>PATCH  /api/drivers/availability    — update availability (DRIVER)</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/drivers")
@RequiredArgsConstructor
@Slf4j
public class DriverController {

    private final DriverService driverService;
    private final MessageSource messageSource;

    /**
     * POST /api/drivers/register
     * Creates a driver profile for the authenticated DRIVER account.
     */
    @PostMapping("/register")
    @PreAuthorize("hasRole('ROLE_DRIVER')")
    public ResponseEntity<ApiResponse<DriverDtos.DriverResponse>> registerDriver(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody DriverDtos.RegisterDriverRequest request) {

        DriverDtos.DriverResponse response = driverService.registerDriver(
                userDetails.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Driver profile created successfully"));
    }

    /**
     * POST /api/drivers/license/upload
     * Uploads a license document (JPEG, PNG, or PDF — max 5MB).
     * Uses multipart/form-data with field name "file".
     */
    @PostMapping(value = "/license/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ROLE_DRIVER')")
    public ResponseEntity<ApiResponse<DriverDtos.DriverResponse>> uploadLicense(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("file") MultipartFile file) {

        DriverDtos.DriverResponse response = driverService.uploadLicense(
                userDetails.getUsername(), file);
        String message = messageSource.getMessage(
                "success.file.uploaded", null, LocaleContextHolder.getLocale());
        return ResponseEntity.ok(ApiResponse.success(response, message));
    }

    /**
     * GET /api/drivers/me
     * Returns the driver profile of the currently authenticated driver.
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('ROLE_DRIVER')")
    public ResponseEntity<ApiResponse<DriverDtos.DriverResponse>> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {

        DriverDtos.DriverResponse response = driverService.getDriverByUsername(
                userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * GET /api/drivers/verified
     * Returns all verified drivers. Available to all authenticated users.
     */
    @GetMapping("/verified")
    public ResponseEntity<ApiResponse<List<DriverDtos.DriverResponse>>> getVerifiedDrivers() {
        List<DriverDtos.DriverResponse> drivers = driverService.getVerifiedDrivers();
        return ResponseEntity.ok(ApiResponse.success(drivers));
    }

    /**
     * GET /api/drivers/{id}
     * Returns a specific driver's public profile.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DriverDtos.DriverResponse>> getDriverById(
            @PathVariable Long id) {

        DriverDtos.DriverResponse response = driverService.getDriverById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * GET /api/drivers
     * Returns all driver profiles. Admin only.
     */
    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<List<DriverDtos.DriverResponse>>> getAllDrivers() {
        List<DriverDtos.DriverResponse> drivers = driverService.getAllDrivers();
        return ResponseEntity.ok(ApiResponse.success(drivers));
    }

    /**
     * PATCH /api/drivers/availability
     * Updates driver's availability status and optionally their location.
     */
    @PatchMapping("/availability")
    @PreAuthorize("hasRole('ROLE_DRIVER')")
    public ResponseEntity<ApiResponse<DriverDtos.DriverResponse>> updateAvailability(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody DriverDtos.UpdateAvailabilityRequest request) {

        DriverDtos.DriverResponse response = driverService.updateAvailability(
                userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
