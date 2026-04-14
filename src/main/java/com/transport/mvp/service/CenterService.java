package com.transport.mvp.service;

import com.transport.mvp.dto.driver.DriverDtos;

import java.util.List;

/**
 * Transport center management service interface.
 */
public interface CenterService {
    List<DriverDtos.CenterResponse> getAllCenters();
    DriverDtos.CenterResponse getCenterById(Long id);
    DriverDtos.CenterResponse createCenter(DriverDtos.CenterResponse request);
}
