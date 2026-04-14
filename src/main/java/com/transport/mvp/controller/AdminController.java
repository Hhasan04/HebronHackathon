package com.transport.mvp.controller;

import com.transport.mvp.dto.auth.AuthDtos;
import com.transport.mvp.dto.driver.DriverDtos;
import com.transport.mvp.repository.AccountRepository;
import com.transport.mvp.repository.BookingRepository;
import com.transport.mvp.repository.DriverRepository;
import com.transport.mvp.repository.RideRequestRepository;
import com.transport.mvp.service.DriverService;
import com.transport.mvp.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Admin-only management controller.
 * All endpoints require ROLE_ADMIN.
 *
 * <p>Endpoints:
 * <ul>
 *   <li>GET   /api/admin/dashboard           — system statistics</li>
 *   <li>GET   /api/admin/accounts            — list all accounts</li>
 *   <li>GET   /api/admin/drivers             — list all drivers</li>
 *   <li>PATCH /api/admin/drivers/{id}/verify — verify/unverify a driver</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ROLE_ADMIN')")
public class AdminController {

    private final DriverService driverService;
    private final AccountRepository accountRepository;
    private final BookingRepository bookingRepository;
    private final DriverRepository driverRepository;
    private final RideRequestRepository rideRequestRepository;

    /**
     * GET /api/admin/dashboard
     * Returns aggregate statistics for the admin dashboard.
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboard() {
        long totalAccounts = accountRepository.count();
        long totalDrivers = driverRepository.count();
        long verifiedDrivers = driverRepository.findByVerifiedTrue().size();
        long totalBookings = bookingRepository.count();
        long pendingRides = rideRequestRepository
                .findByStatus(com.transport.mvp.model.RideRequest.Status.PENDING).size();

        Map<String, Object> stats = Map.of(
                "totalAccounts", totalAccounts,
                "totalDrivers", totalDrivers,
                "verifiedDrivers", verifiedDrivers,
                "totalBookings", totalBookings,
                "pendingRides", pendingRides,
                "appName", "فلسطين ترانسبورت"
        );

        return ResponseEntity.ok(ApiResponse.success(stats, "Dashboard data loaded"));
    }

    /**
     * GET /api/admin/accounts
     * Lists all user accounts in the system.
     */
    @GetMapping("/accounts")
    public ResponseEntity<ApiResponse<List<AuthDtos.AccountResponse>>> getAllAccounts() {
        List<AuthDtos.AccountResponse> accounts = accountRepository.findAll().stream()
                .map(AuthDtos.AccountResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(accounts));
    }

    /**
     * GET /api/admin/drivers
     * Lists all driver profiles (verified and unverified).
     */
    @GetMapping("/drivers")
    public ResponseEntity<ApiResponse<List<DriverDtos.DriverResponse>>> getAllDrivers() {
        List<DriverDtos.DriverResponse> drivers = driverService.getAllDrivers();
        return ResponseEntity.ok(ApiResponse.success(drivers));
    }

    /**
     * PATCH /api/admin/drivers/{id}/verify?verified=true
     * Approves or revokes a driver's verification status.
     * Only verified drivers can accept ride requests.
     *
     * @param id       driver's database ID
     * @param verified true to verify, false to revoke
     */
    @PatchMapping("/drivers/{id}/verify")
    public ResponseEntity<ApiResponse<DriverDtos.DriverResponse>> verifyDriver(
            @PathVariable Long id,
            @RequestParam boolean verified) {

        DriverDtos.DriverResponse response = driverService.verifyDriver(id, verified);
        String message = verified
                ? "Driver verified successfully"
                : "Driver verification revoked";
        log.info("Admin {} driver ID: {}", verified ? "verified" : "unverified", id);
        return ResponseEntity.ok(ApiResponse.success(response, message));
    }
}
