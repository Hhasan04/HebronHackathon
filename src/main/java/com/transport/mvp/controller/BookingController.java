package com.transport.mvp.controller;

import com.transport.mvp.dto.booking.BookingDtos;
import com.transport.mvp.service.BookingService;
import com.transport.mvp.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Booking and ride request controller.
 *
 * <p>Ride Request Endpoints:
 * <ul>
 *   <li>POST   /api/bookings/rides            — create ride request (PASSENGER)</li>
 *   <li>GET    /api/bookings/rides/pending     — list pending rides (DRIVER)</li>
 *   <li>GET    /api/bookings/rides/my          — my ride requests (PASSENGER)</li>
 *   <li>POST   /api/bookings/rides/{id}/accept — accept ride (DRIVER)</li>
 *   <li>POST   /api/bookings/rides/{id}/complete — complete ride (DRIVER)</li>
 *   <li>POST   /api/bookings/rides/{id}/cancel  — cancel ride (PASSENGER/ADMIN)</li>
 * </ul>
 *
 * <p>Booking Endpoints:
 * <ul>
 *   <li>GET    /api/bookings/my               — my bookings</li>
 *   <li>GET    /api/bookings/{id}             — booking by ID</li>
 *   <li>GET    /api/bookings/ref/{reference}  — booking by reference</li>
 *   <li>POST   /api/bookings/{id}/rate        — rate a booking (PASSENGER)</li>
 * </ul>
 *
 * <p>Route Price Endpoints:
 * <ul>
 *   <li>GET    /api/bookings/routes           — all route prices</li>
 *   <li>GET    /api/bookings/routes/price     — price for specific route</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Slf4j
public class BookingController {

    private final BookingService bookingService;
    private final MessageSource messageSource;

    // ─── Ride Requests ──────────────────────────────────────────────────────────

    /**
     * POST /api/bookings/rides
     * Creates a new ride request. Passengers only.
     */
    @PostMapping("/rides")
    @PreAuthorize("hasRole('ROLE_PASSENGER')")
    public ResponseEntity<ApiResponse<BookingDtos.RideRequestResponse>> createRideRequest(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody BookingDtos.CreateRideRequest request) {

        BookingDtos.RideRequestResponse response = bookingService.createRideRequest(
                userDetails.getUsername(), request);
        String message = messageSource.getMessage(
                "success.booking.created", null, LocaleContextHolder.getLocale());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, message));
    }

    /**
     * GET /api/bookings/rides/pending
     * Lists all pending ride requests for drivers to see and accept.
     */
    @GetMapping("/rides/pending")
    @PreAuthorize("hasAnyRole('ROLE_DRIVER', 'ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<List<BookingDtos.RideRequestResponse>>> getPendingRides() {
        List<BookingDtos.RideRequestResponse> rides = bookingService.getPendingRides();
        return ResponseEntity.ok(ApiResponse.success(rides));
    }

    /**
     * GET /api/bookings/rides/my?page=0&size=10
     * Returns the authenticated passenger's ride request history.
     */
    @GetMapping("/rides/my")
    @PreAuthorize("hasRole('ROLE_PASSENGER')")
    public ResponseEntity<ApiResponse<Page<BookingDtos.RideRequestResponse>>> getMyRides(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<BookingDtos.RideRequestResponse> rides = bookingService.getMyRideRequests(
                userDetails.getUsername(),
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return ResponseEntity.ok(ApiResponse.success(rides));
    }

    /**
     * POST /api/bookings/rides/{id}/accept
     * Driver accepts a pending ride request. Only verified drivers allowed.
     */
    @PostMapping("/rides/{id}/accept")
    @PreAuthorize("hasRole('ROLE_DRIVER')")
    public ResponseEntity<ApiResponse<BookingDtos.RideRequestResponse>> acceptRide(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {

        BookingDtos.RideRequestResponse response = bookingService.acceptRide(
                userDetails.getUsername(), id);
        String message = messageSource.getMessage(
                "success.ride.accepted", null, LocaleContextHolder.getLocale());
        return ResponseEntity.ok(ApiResponse.success(response, message));
    }

    /**
     * POST /api/bookings/rides/{id}/complete
     * Driver marks a ride as completed.
     */
    @PostMapping("/rides/{id}/complete")
    @PreAuthorize("hasRole('ROLE_DRIVER')")
    public ResponseEntity<ApiResponse<BookingDtos.RideRequestResponse>> completeRide(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {

        BookingDtos.RideRequestResponse response = bookingService.completeRide(
                userDetails.getUsername(), id);
        String message = messageSource.getMessage(
                "success.ride.completed", null, LocaleContextHolder.getLocale());
        return ResponseEntity.ok(ApiResponse.success(response, message));
    }

    /**
     * POST /api/bookings/rides/{id}/cancel
     * Cancels a ride request. Passenger can cancel their own; admin can cancel any.
     */
    @PostMapping("/rides/{id}/cancel")
    @PreAuthorize("hasAnyRole('ROLE_PASSENGER', 'ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<BookingDtos.RideRequestResponse>> cancelRide(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {

        BookingDtos.RideRequestResponse response = bookingService.cancelRideRequest(
                userDetails.getUsername(), id);
        String message = messageSource.getMessage(
                "success.booking.cancelled", null, LocaleContextHolder.getLocale());
        return ResponseEntity.ok(ApiResponse.success(response, message));
    }

    // ─── Bookings ───────────────────────────────────────────────────────────────

    /**
     * GET /api/bookings/my?page=0&size=10
     * Returns the authenticated user's bookings.
     * Works for both passengers and drivers.
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<Page<BookingDtos.BookingResponse>>> getMyBookings(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<BookingDtos.BookingResponse> bookings = bookingService.getMyBookings(
                userDetails.getUsername(),
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return ResponseEntity.ok(ApiResponse.success(bookings));
    }

    /**
     * GET /api/bookings/{id}
     * Returns a specific booking by database ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingDtos.BookingResponse>> getBookingById(
            @PathVariable Long id) {

        BookingDtos.BookingResponse response = bookingService.getBookingById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * GET /api/bookings/ref/{reference}
     * Returns a booking by its human-readable reference code (e.g., PT-2024-01001).
     */
    @GetMapping("/ref/{reference}")
    public ResponseEntity<ApiResponse<BookingDtos.BookingResponse>> getBookingByReference(
            @PathVariable String reference) {

        BookingDtos.BookingResponse response = bookingService.getBookingByReference(reference);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * POST /api/bookings/{id}/rate
     * Passenger rates a completed booking (1–5 stars + optional review text).
     */
    @PostMapping("/{id}/rate")
    @PreAuthorize("hasRole('ROLE_PASSENGER')")
    public ResponseEntity<ApiResponse<BookingDtos.BookingResponse>> rateBooking(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody BookingDtos.RatingRequest request) {

        BookingDtos.BookingResponse response = bookingService.rateBooking(
                userDetails.getUsername(), id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Rating submitted successfully"));
    }

    // ─── Route Prices ───────────────────────────────────────────────────────────

    /**
     * GET /api/bookings/routes
     * Returns all active route prices in ILS (شيكل).
     */
    @GetMapping("/routes")
    public ResponseEntity<ApiResponse<List<BookingDtos.RoutePriceResponse>>> getAllRoutes() {
        List<BookingDtos.RoutePriceResponse> routes = bookingService.getAllRoutePrices();
        return ResponseEntity.ok(ApiResponse.success(routes));
    }

    /**
     * GET /api/bookings/routes/price?from=رام الله&to=القدس
     * Returns the price for a specific route.
     */
    @GetMapping("/routes/price")
    public ResponseEntity<ApiResponse<BookingDtos.RoutePriceResponse>> getRoutePrice(
            @RequestParam String from,
            @RequestParam String to) {

        BookingDtos.RoutePriceResponse response = bookingService.getRoutePrice(from, to);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
