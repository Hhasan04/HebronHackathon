package com.transport.mvp.service.impl;

import com.transport.mvp.dto.driver.DriverDtos;
import com.transport.mvp.model.Center;
import com.transport.mvp.repository.CenterRepository;
import com.transport.mvp.service.CenterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Transport center management service implementation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CenterServiceImpl implements CenterService {

    private final CenterRepository centerRepository;
    private final MessageSource messageSource;

    @Override
    @Transactional(readOnly = true)
    public List<DriverDtos.CenterResponse> getAllCenters() {
        return centerRepository.findByActiveTrue().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DriverDtos.CenterResponse getCenterById(Long id) {
        var locale = LocaleContextHolder.getLocale();
        Center center = centerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("error.center.not.found", null, locale)));
        return toResponse(center);
    }

    @Override
    @Transactional
    public DriverDtos.CenterResponse createCenter(DriverDtos.CenterResponse req) {
        Center center = Center.builder()
                .nameAr(req.nameAr())
                .nameEn(req.nameEn())
                .city(req.city())
                .address(req.address())
                .phone(req.phone())
                .active(true)
                .build();
        center = centerRepository.save(center);
        log.info("Center created: {}", center.getNameAr());
        return toResponse(center);
    }

    private DriverDtos.CenterResponse toResponse(Center c) {
        return new DriverDtos.CenterResponse(
                c.getId(), c.getNameAr(), c.getNameEn(),
                c.getCity(), c.getAddress(), c.getPhone(), c.getActive());
    }
}
