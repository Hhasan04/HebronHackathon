package com.transport.mvp.controller;

import com.transport.mvp.dto.driver.DriverDtos;
import com.transport.mvp.service.CenterService;
import com.transport.mvp.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Transport center management controller.
 *
 * <p>Endpoints:
 * <ul>
 *   <li>GET  /api/centers      — list all active centers (public)</li>
 *   <li>GET  /api/centers/{id} — get center details (public)</li>
 *   <li>POST /api/centers      — create new center (ADMIN only)</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/centers")
@RequiredArgsConstructor
@Slf4j
public class CenterController {

    private final CenterService centerService;
    private final MessageSource messageSource;

    /**
     * GET /api/centers
     * Returns all active transport centers.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<DriverDtos.CenterResponse>>> getAllCenters() {
        List<DriverDtos.CenterResponse> centers = centerService.getAllCenters();
        return ResponseEntity.ok(ApiResponse.success(centers));
    }

    /**
     * GET /api/centers/{id}
     * Returns a specific center's details.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DriverDtos.CenterResponse>> getCenterById(
            @PathVariable Long id) {

        DriverDtos.CenterResponse center = centerService.getCenterById(id);
        return ResponseEntity.ok(ApiResponse.success(center));
    }

    /**
     * POST /api/centers
     * Creates a new transport center. Admin only.
     */
    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<DriverDtos.CenterResponse>> createCenter(
            @RequestBody DriverDtos.CenterResponse request) {

        DriverDtos.CenterResponse created = centerService.createCenter(request);
        String message = messageSource.getMessage(
                "success.center.created", null, LocaleContextHolder.getLocale());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, message));
    }
}
