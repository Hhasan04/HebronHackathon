package com.transport.mvp.repository;

import com.transport.mvp.model.Center;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Center entity operations.
 */
@Repository
public interface CenterRepository extends JpaRepository<Center, Long> {

    List<Center> findByActiveTrue();

    List<Center> findByCityIgnoreCase(String city);
}
