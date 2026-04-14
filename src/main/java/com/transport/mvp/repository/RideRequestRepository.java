package com.transport.mvp.repository;

import com.transport.mvp.model.RideRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for RideRequest entity operations.
 */
@Repository
public interface RideRequestRepository extends JpaRepository<RideRequest, Long> {

    Page<RideRequest> findByPassengerId(Long passengerId, Pageable pageable);

    Page<RideRequest> findByDriverId(Long driverId, Pageable pageable);

    List<RideRequest> findByStatus(RideRequest.Status status);

    Page<RideRequest> findByStatus(RideRequest.Status status, Pageable pageable);

    @Query("SELECT r FROM RideRequest r WHERE r.status = 'PENDING' ORDER BY r.createdAt DESC")
    List<RideRequest> findAllPendingOrderByCreatedAtDesc();

    boolean existsByPassengerIdAndStatus(Long passengerId, RideRequest.Status status);
}
