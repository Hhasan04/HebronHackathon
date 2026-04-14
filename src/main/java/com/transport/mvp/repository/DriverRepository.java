package com.transport.mvp.repository;

import com.transport.mvp.model.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Driver entity operations.
 */
@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {

    Optional<Driver> findByAccountId(Long accountId);

    Optional<Driver> findByAccountUsername(String username);

    List<Driver> findByVerifiedTrue();

    List<Driver> findByVerifiedTrueAndAvailableTrue();

    List<Driver> findByCenterId(Long centerId);

    List<Driver> findByCenterIdAndVerifiedTrue(Long centerId);

    @Query("SELECT d FROM Driver d WHERE d.verified = true AND d.available = true AND d.center.id = :centerId")
    List<Driver> findAvailableVerifiedDriversByCenter(Long centerId);
}
