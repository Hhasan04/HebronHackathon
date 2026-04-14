package com.transport.mvp.repository;

import com.transport.mvp.model.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Booking entity operations.
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingReference(String bookingReference);

    Page<Booking> findByPassengerId(Long passengerId, Pageable pageable);

    Page<Booking> findByDriverId(Long driverId, Pageable pageable);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.driver.id = :driverId AND b.status = 'COMPLETED'")
    long countCompletedByDriverId(Long driverId);

    @Query("SELECT COUNT(b) FROM Booking b")
    long countAllBookings();
}
