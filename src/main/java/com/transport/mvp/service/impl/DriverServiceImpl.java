package com.transport.mvp.service.impl;

import com.transport.mvp.dto.driver.DriverDtos;
import com.transport.mvp.model.*;
import com.transport.mvp.repository.*;
import com.transport.mvp.service.DriverService;
import com.transport.mvp.util.FileStorageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Driver management service — handles registration, license upload, and verification.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DriverServiceImpl implements DriverService {

    private final DriverRepository driverRepository;
    private final AccountRepository accountRepository;
    private final CenterRepository centerRepository;
    private final CarRepository carRepository;
    private final FileStorageUtil fileStorageUtil;
    private final MessageSource messageSource;

    @Value("${server.port:8080}")
    private String serverPort;

    private String getBaseUrl() {
        return "http://localhost:" + serverPort;
    }

    @Override
    @Transactional
    public DriverDtos.DriverResponse registerDriver(String username, DriverDtos.RegisterDriverRequest req) {
        var locale = LocaleContextHolder.getLocale();

        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("error.user.not.found", null, locale)));

        if (driverRepository.findByAccountId(account.getId()).isPresent()) {
            throw new IllegalStateException("Driver profile already exists for this account");
        }

        Center center = centerRepository.findById(req.centerId())
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("error.center.not.found", null, locale)));

        // Build and save car
        Car car = Car.builder()
                .plateNumber(req.plateNumber())
                .make(req.make())
                .model(req.model())
                .year(req.year())
                .capacity(req.capacity())
                .color(req.color())
                .type(req.carType() != null ? req.carType() : Car.CarType.SEDAN)
                .build();
        car = carRepository.save(car);

        // Build driver profile
        Driver driver = Driver.builder()
                .account(account)
                .center(center)
                .car(car)
                .licenseNumber(req.licenseNumber())
                .licenseExpiry(req.licenseExpiry())
                .verified(false)
                .available(true)
                .rating(0.0)
                .totalRides(0)
                .build();

        driver = driverRepository.save(driver);
        log.info("Driver profile created for: {}", username);

        return DriverDtos.DriverResponse.from(driver, getBaseUrl());
    }

    @Override
    @Transactional
    public DriverDtos.DriverResponse uploadLicense(String username, MultipartFile file) {
        var locale = LocaleContextHolder.getLocale();

        Driver driver = driverRepository.findByAccountUsername(username)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("error.driver.not.found", null, locale)));

        String filename = fileStorageUtil.storeFile(file, driver.getId());
        driver.setLicenseFilePath(filename);
        driver = driverRepository.save(driver);

        log.info("License uploaded for driver: {}", username);
        return DriverDtos.DriverResponse.from(driver, getBaseUrl());
    }

    @Override
    @Transactional(readOnly = true)
    public DriverDtos.DriverResponse getDriverByUsername(String username) {
        var locale = LocaleContextHolder.getLocale();
        Driver driver = driverRepository.findByAccountUsername(username)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("error.driver.not.found", null, locale)));
        return DriverDtos.DriverResponse.from(driver, getBaseUrl());
    }

    @Override
    @Transactional(readOnly = true)
    public DriverDtos.DriverResponse getDriverById(Long driverId) {
        var locale = LocaleContextHolder.getLocale();
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("error.driver.not.found", null, locale)));
        return DriverDtos.DriverResponse.from(driver, getBaseUrl());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DriverDtos.DriverResponse> getAllDrivers() {
        return driverRepository.findAll().stream()
                .map(d -> DriverDtos.DriverResponse.from(d, getBaseUrl()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DriverDtos.DriverResponse> getVerifiedDrivers() {
        return driverRepository.findByVerifiedTrue().stream()
                .map(d -> DriverDtos.DriverResponse.from(d, getBaseUrl()))
                .toList();
    }

    @Override
    @Transactional
    public DriverDtos.DriverResponse verifyDriver(Long driverId, boolean verified) {
        var locale = LocaleContextHolder.getLocale();
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("error.driver.not.found", null, locale)));
        driver.setVerified(verified);
        driver = driverRepository.save(driver);
        log.info("Driver {} verification set to: {}", driverId, verified);
        return DriverDtos.DriverResponse.from(driver, getBaseUrl());
    }

    @Override
    @Transactional
    public DriverDtos.DriverResponse updateAvailability(String username, DriverDtos.UpdateAvailabilityRequest req) {
        var locale = LocaleContextHolder.getLocale();
        Driver driver = driverRepository.findByAccountUsername(username)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("error.driver.not.found", null, locale)));
        driver.setAvailable(req.available());
        if (req.latitude() != null) driver.setLatitude(req.latitude());
        if (req.longitude() != null) driver.setLongitude(req.longitude());
        driver = driverRepository.save(driver);
        return DriverDtos.DriverResponse.from(driver, getBaseUrl());
    }
}
