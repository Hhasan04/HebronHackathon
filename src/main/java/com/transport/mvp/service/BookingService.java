package com.transport.mvp.service;

import com.transport.mvp.dto.booking.BookingDtos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Booking and ride request management service interface.
 */
public interface BookingService {

    // ─── Ride Requests ──────────────────────────────────────────────────────

    BookingDtos.RideRequestResponse createRideRequest(String passengerUsername,
                                                       BookingDtos.CreateRideRequest request);

    BookingDtos.RideRequestResponse acceptRide(String driverUsername, Long rideRequestId);

    BookingDtos.RideRequestResponse completeRide(String driverUsername, Long rideRequestId);

    BookingDtos.RideRequestResponse cancelRideRequest(String username, Long rideRequestId);

    List<BookingDtos.RideRequestResponse> getPendingRides();

    Page<BookingDtos.RideRequestResponse> getMyRideRequests(String username, Pageable pageable);

    // ─── Bookings ───────────────────────────────────────────────────────────

    BookingDtos.BookingResponse getBookingById(Long bookingId);

    BookingDtos.BookingResponse getBookingByReference(String reference);

    Page<BookingDtos.BookingResponse> getMyBookings(String username, Pageable pageable);

    BookingDtos.BookingResponse rateBooking(String username, Long bookingId,
                                            BookingDtos.RatingRequest request);

    // ─── Route Prices ───────────────────────────────────────────────────────

    List<BookingDtos.RoutePriceResponse> getAllRoutePrices();

    BookingDtos.RoutePriceResponse getRoutePrice(String fromCity, String toCity);
}
