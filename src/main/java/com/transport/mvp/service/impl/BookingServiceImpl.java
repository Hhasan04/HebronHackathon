package com.transport.mvp.service.impl;

import com.transport.mvp.dto.booking.BookingDtos;
import com.transport.mvp.model.*;
import com.transport.mvp.repository.*;
import com.transport.mvp.service.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Booking and ride request service implementation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final RideRequestRepository rideRequestRepository;
    private final BookingRepository bookingRepository;
    private final AccountRepository accountRepository;
    private final DriverRepository driverRepository;
    private final RoutePriceRepository routePriceRepository;
    private final MessageSource messageSource;

    // Simple in-memory counter for booking reference generation
    private final AtomicLong bookingCounter = new AtomicLong(1000);

    // ─── Ride Requests ──────────────────────────────────────────────────────

    @Override
    @Transactional
    public BookingDtos.RideRequestResponse createRideRequest(String passengerUsername,
                                                              BookingDtos.CreateRideRequest req) {
        var locale = LocaleContextHolder.getLocale();

        Account passenger = accountRepository.findByUsername(passengerUsername)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("error.user.not.found", null, locale)));

        // Look up the route price for quoting
        var routePrice = routePriceRepository
                .findByFromCityAndToCity(req.fromLocation(), req.toLocation())
                .orElse(null);

        RideRequest rideRequest = RideRequest.builder()
                .passenger(passenger)
                .fromLocation(req.fromLocation())
                .toLocation(req.toLocation())
                .pickupAddress(req.pickupAddress())
                .passengerCount(req.passengerCount() != null ? req.passengerCount() : 1)
                .quotedPrice(routePrice != null ? routePrice.getPrice() : null)
                .status(RideRequest.Status.PENDING)
                .scheduledAt(req.scheduledAt())
                .notes(req.notes())
                .build();

        rideRequest = rideRequestRepository.save(rideRequest);
        log.info("Ride request created: {} → {}, by: {}", req.fromLocation(), req.toLocation(), passengerUsername);

        return BookingDtos.RideRequestResponse.from(rideRequest);
    }

    @Override
    @Transactional
    public BookingDtos.RideRequestResponse acceptRide(String driverUsername, Long rideRequestId) {
        var locale = LocaleContextHolder.getLocale();

        Driver driver = driverRepository.findByAccountUsername(driverUsername)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("error.driver.not.found", null, locale)));

        // Only verified drivers can accept rides
        if (!driver.getVerified()) {
            throw new IllegalStateException(
                    messageSource.getMessage("error.driver.not.verified", null, locale));
        }

        RideRequest rideRequest = rideRequestRepository.findById(rideRequestId)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("error.ride.not.found", null, locale)));

        if (rideRequest.getStatus() != RideRequest.Status.PENDING) {
            throw new IllegalStateException(
                    messageSource.getMessage("error.ride.already.taken", null, locale));
        }

        // Update ride request
        rideRequest.setDriver(driver);
        rideRequest.setStatus(RideRequest.Status.ACCEPTED);
        rideRequest.setAcceptedAt(LocalDateTime.now());
        rideRequest = rideRequestRepository.save(rideRequest);

        // Create a booking record
        String ref = generateBookingReference();
        Booking booking = Booking.builder()
                .bookingReference(ref)
                .rideRequest(rideRequest)
                .passenger(rideRequest.getPassenger())
                .driver(driver)
                .finalPrice(rideRequest.getQuotedPrice() != null
                        ? rideRequest.getQuotedPrice()
                        : java.math.BigDecimal.ZERO)
                .status(Booking.BookingStatus.CONFIRMED)
                .paymentMethod(Booking.PaymentMethod.CASH)
                .build();
        bookingRepository.save(booking);

        log.info("Ride {} accepted by driver: {}, booking ref: {}", rideRequestId, driverUsername, ref);
        return BookingDtos.RideRequestResponse.from(rideRequest);
    }

    @Override
    @Transactional
    public BookingDtos.RideRequestResponse completeRide(String driverUsername, Long rideRequestId) {
        var locale = LocaleContextHolder.getLocale();

        Driver driver = driverRepository.findByAccountUsername(driverUsername)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("error.driver.not.found", null, locale)));

        RideRequest rideRequest = rideRequestRepository.findById(rideRequestId)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("error.ride.not.found", null, locale)));

        if (!rideRequest.getDriver().getId().equals(driver.getId())) {
            throw new IllegalStateException(
                    messageSource.getMessage("error.access.denied", null, locale));
        }

        rideRequest.setStatus(RideRequest.Status.COMPLETED);
        rideRequest.setCompletedAt(LocalDateTime.now());
        rideRequest = rideRequestRepository.save(rideRequest);

        // Update booking status
        if (rideRequest.getBooking() != null) {
            Booking booking = rideRequest.getBooking();
            booking.setStatus(Booking.BookingStatus.COMPLETED);
            bookingRepository.save(booking);
        }

        // Increment driver's total rides
        driver.setTotalRides(driver.getTotalRides() + 1);
        driverRepository.save(driver);

        log.info("Ride {} completed by driver: {}", rideRequestId, driverUsername);
        return BookingDtos.RideRequestResponse.from(rideRequest);
    }

    @Override
    @Transactional
    public BookingDtos.RideRequestResponse cancelRideRequest(String username, Long rideRequestId) {
        var locale = LocaleContextHolder.getLocale();

        RideRequest rideRequest = rideRequestRepository.findById(rideRequestId)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("error.ride.not.found", null, locale)));

        // Passenger can cancel their own; admin can cancel any
        Account account = accountRepository.findByUsername(username).orElseThrow();
        boolean isAdmin = account.getRole() == Account.Role.ROLE_ADMIN;
        boolean isOwner = rideRequest.getPassenger().getUsername().equals(username);

        if (!isAdmin && !isOwner) {
            throw new IllegalStateException(
                    messageSource.getMessage("error.access.denied", null, locale));
        }

        rideRequest.setStatus(RideRequest.Status.CANCELLED);
        rideRequest = rideRequestRepository.save(rideRequest);

        // Cancel associated booking if exists
        if (rideRequest.getBooking() != null) {
            Booking booking = rideRequest.getBooking();
            booking.setStatus(Booking.BookingStatus.CANCELLED);
            bookingRepository.save(booking);
        }

        return BookingDtos.RideRequestResponse.from(rideRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingDtos.RideRequestResponse> getPendingRides() {
        return rideRequestRepository.findAllPendingOrderByCreatedAtDesc().stream()
                .map(BookingDtos.RideRequestResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookingDtos.RideRequestResponse> getMyRideRequests(String username, Pageable pageable) {
        Account account = accountRepository.findByUsername(username).orElseThrow();
        return rideRequestRepository.findByPassengerId(account.getId(), pageable)
                .map(BookingDtos.RideRequestResponse::from);
    }

    // ─── Bookings ───────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public BookingDtos.BookingResponse getBookingById(Long bookingId) {
        var locale = LocaleContextHolder.getLocale();
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("error.booking.not.found", null, locale)));
        return BookingDtos.BookingResponse.from(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingDtos.BookingResponse getBookingByReference(String reference) {
        var locale = LocaleContextHolder.getLocale();
        Booking booking = bookingRepository.findByBookingReference(reference)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("error.booking.not.found", null, locale)));
        return BookingDtos.BookingResponse.from(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookingDtos.BookingResponse> getMyBookings(String username, Pageable pageable) {
        Account account = accountRepository.findByUsername(username).orElseThrow();

        // For drivers, return their driver bookings; for passengers, return passenger bookings
        if (account.getRole() == Account.Role.ROLE_DRIVER) {
            return driverRepository.findByAccountUsername(username)
                    .map(d -> bookingRepository.findByDriverId(d.getId(), pageable)
                            .map(BookingDtos.BookingResponse::from))
                    .orElseGet(Page::empty);
        }
        return bookingRepository.findByPassengerId(account.getId(), pageable)
                .map(BookingDtos.BookingResponse::from);
    }

    @Override
    @Transactional
    public BookingDtos.BookingResponse rateBooking(String username, Long bookingId,
                                                    BookingDtos.RatingRequest request) {
        var locale = LocaleContextHolder.getLocale();

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("error.booking.not.found", null, locale)));

        if (!booking.getPassenger().getUsername().equals(username)) {
            throw new IllegalStateException(
                    messageSource.getMessage("error.access.denied", null, locale));
        }

        booking.setRating(request.rating());
        booking.setReview(request.review());
        booking = bookingRepository.save(booking);

        // Recalculate driver average rating
        updateDriverRating(booking.getDriver());

        return BookingDtos.BookingResponse.from(booking);
    }

    // ─── Route Prices ───────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<BookingDtos.RoutePriceResponse> getAllRoutePrices() {
        return routePriceRepository.findByActiveTrue().stream()
                .map(r -> new BookingDtos.RoutePriceResponse(
                        r.getId(), r.getFromCity(), r.getToCity(),
                        r.getFromCityEn(), r.getToCityEn(),
                        r.getPrice(), r.getEstimatedMinutes(), r.getDistanceKm()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BookingDtos.RoutePriceResponse getRoutePrice(String fromCity, String toCity) {
        var locale = LocaleContextHolder.getLocale();
        var r = routePriceRepository.findByFromCityAndToCity(fromCity, toCity)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("error.not.found", null, locale)));
        return new BookingDtos.RoutePriceResponse(
                r.getId(), r.getFromCity(), r.getToCity(),
                r.getFromCityEn(), r.getToCityEn(),
                r.getPrice(), r.getEstimatedMinutes(), r.getDistanceKm());
    }

    // ─── Private Helpers ────────────────────────────────────────────────────

    private String generateBookingReference() {
        String year = String.valueOf(LocalDateTime.now().getYear());
        long seq = bookingCounter.getAndIncrement();
        return String.format("PT-%s-%05d", year, seq);
    }

    private void updateDriverRating(Driver driver) {
        // Simple average from all completed, rated bookings
        bookingRepository.findByDriverId(driver.getId(),
                        org.springframework.data.domain.Pageable.unpaged())
                .stream()
                .filter(b -> b.getRating() != null)
                .mapToInt(Booking::getRating)
                .average()
                .ifPresent(avg -> {
                    driver.setRating(avg);
                    driverRepository.save(driver);
                });
    }
}
