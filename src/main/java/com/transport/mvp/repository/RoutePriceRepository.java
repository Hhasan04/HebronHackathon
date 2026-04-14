package com.transport.mvp.repository;

import com.transport.mvp.model.RoutePrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for RoutePrice entity operations.
 */
@Repository
public interface RoutePriceRepository extends JpaRepository<RoutePrice, Long> {

    Optional<RoutePrice> findByFromCityAndToCity(String fromCity, String toCity);

    List<RoutePrice> findByActiveTrue();

    List<RoutePrice> findByFromCityAndActiveTrueOrderByPrice(String fromCity);
}
