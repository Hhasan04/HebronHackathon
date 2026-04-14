package com.transport.mvp;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * فلسطين ترانسبورت - Palestine Transport MVP
 * Main application entry point for the Transport & Booking Management System.
 *
 * <p>This system provides transport management capabilities including:
 * <ul>
 *   <li>Ride booking and management</li>
 *   <li>Driver verification and assignment</li>
 *   <li>Transport center management</li>
 *   <li>Route pricing configuration</li>
 * </ul>
 *
 * <p>Supports Arabic (العربية) and English languages.
 */
@SpringBootApplication
@EnableJpaAuditing
@Slf4j
public class MvpApplication {

    public static void main(String[] args) {
        SpringApplication.run(MvpApplication.class, args);
        log.info("╔═══════════════════════════════════════════════════╗");
        log.info("║   🇵🇸  فلسطين ترانسبورت - Palestine Transport    ║");
        log.info("║       Transport & Booking Management System        ║");
        log.info("║          Running on http://localhost:8080           ║");
        log.info("╚═══════════════════════════════════════════════════╝");
    }
}
