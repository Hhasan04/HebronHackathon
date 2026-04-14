package com.transport.mvp.service;

import com.transport.mvp.dto.driver.DriverDtos;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Driver management service interface.
 */
public interface DriverService {

    DriverDtos.DriverResponse registerDriver(String username, DriverDtos.RegisterDriverRequest request);

    DriverDtos.DriverResponse uploadLicense(String username, MultipartFile file);

    DriverDtos.DriverResponse getDriverByUsername(String username);

    DriverDtos.DriverResponse getDriverById(Long driverId);

    List<DriverDtos.DriverResponse> getAllDrivers();

    List<DriverDtos.DriverResponse> getVerifiedDrivers();

    DriverDtos.DriverResponse verifyDriver(Long driverId, boolean verified);

    DriverDtos.DriverResponse updateAvailability(String username, DriverDtos.UpdateAvailabilityRequest request);
}
