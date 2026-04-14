package com.transport.mvp.util;

import com.transport.mvp.model.*;
import com.transport.mvp.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Seed data initializer for Palestine Transport MVP.
 * Runs on application startup and populates:
 *  - 3 transport centers (مراكز النقل)
 *  - 10 route prices covering major Palestinian cities (أسعار المسارات)
 *  - 4 test accounts (مستخدمو الاختبار)
 *  - 1 fully verified driver with car (سائق موثق)
 *  - 2 sample ride requests (طلبات رحلة تجريبية)
 *
 * <p>Seed runs only if no centers exist yet (idempotent).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final AccountRepository accountRepository;
    private final CenterRepository centerRepository;
    private final CarRepository carRepository;
    private final DriverRepository driverRepository;
    private final RoutePriceRepository routePriceRepository;
    private final RideRequestRepository rideRequestRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (centerRepository.count() > 0) {
            log.info("🌱 Seed data already present — skipping.");
            return;
        }
        log.info("🌱 Seeding Palestine Transport data...");

        List<Center> centers = seedCenters();
        seedRoutePrices();
        List<Account> accounts = seedAccounts();
        seedDriver(accounts.get(1), centers.get(0)); // driver account + Ramallah center
        seedRideRequests(accounts.get(0), accounts.get(2)); // two passengers

        log.info("✅ Seed data loaded successfully.");
        log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        log.info("  Test Accounts:");
        log.info("  admin       / admin123    → ROLE_ADMIN");
        log.info("  driver1     / driver123   → ROLE_DRIVER  (verified)");
        log.info("  passenger1  / pass123     → ROLE_PASSENGER");
        log.info("  passenger2  / pass123     → ROLE_PASSENGER");
        log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    // ─── Centers ────────────────────────────────────────────────────────────────

    private List<Center> seedCenters() {
        Center ramallah = centerRepository.save(Center.builder()
                .nameAr("مركز نقل رام الله")
                .nameEn("Ramallah Transport Center")
                .city("رام الله")
                .address("شارع الإرسال، رام الله، فلسطين")
                .phone("+970-2-295-1234")
                .active(true)
                .build());

        Center jerusalem = centerRepository.save(Center.builder()
                .nameAr("مركز نقل القدس")
                .nameEn("Jerusalem Transport Center")
                .city("القدس")
                .address("شارع صلاح الدين، القدس")
                .phone("+970-2-627-5678")
                .active(true)
                .build());

        Center nablus = centerRepository.save(Center.builder()
                .nameAr("مركز نقل نابلس")
                .nameEn("Nablus Transport Center")
                .city("نابلس")
                .address("شارع فيصل، نابلس، فلسطين")
                .phone("+970-9-238-9012")
                .active(true)
                .build());

        log.info("  ✓ Centers seeded: رام الله، القدس، نابلس");
        return List.of(ramallah, jerusalem, nablus);
    }

    // ─── Route Prices ────────────────────────────────────────────────────────────

    private void seedRoutePrices() {
        List<RoutePrice> routes = List.of(
                route("رام الله",  "القدس",     "Ramallah", "Jerusalem",  new BigDecimal("10.00"), 30, 15.0),
                route("القدس",     "رام الله",   "Jerusalem","Ramallah",   new BigDecimal("10.00"), 30, 15.0),
                route("رام الله",  "نابلس",      "Ramallah", "Nablus",     new BigDecimal("25.00"), 60, 65.0),
                route("نابلس",     "رام الله",   "Nablus",   "Ramallah",   new BigDecimal("25.00"), 60, 65.0),
                route("رام الله",  "بيت لحم",    "Ramallah", "Bethlehem",  new BigDecimal("15.00"), 40, 20.0),
                route("بيت لحم",   "القدس",      "Bethlehem","Jerusalem",  new BigDecimal("8.00"),  20, 9.0),
                route("نابلس",     "جنين",       "Nablus",   "Jenin",      new BigDecimal("20.00"), 45, 45.0),
                route("رام الله",  "أريحا",      "Ramallah", "Jericho",    new BigDecimal("18.00"), 45, 30.0),
                route("الخليل",    "بيت لحم",    "Hebron",   "Bethlehem",  new BigDecimal("12.00"), 35, 25.0),
                route("رام الله",  "طولكرم",     "Ramallah", "Tulkarm",    new BigDecimal("22.00"), 55, 55.0)
        );
        routePriceRepository.saveAll(routes);
        log.info("  ✓ Route prices seeded: {} routes", routes.size());
    }

    private RoutePrice route(String fromAr, String toAr, String fromEn, String toEn,
                              BigDecimal price, int minutes, double km) {
        return RoutePrice.builder()
                .fromCity(fromAr)
                .toCity(toAr)
                .fromCityEn(fromEn)
                .toCityEn(toEn)
                .price(price)
                .estimatedMinutes(minutes)
                .distanceKm(km)
                .active(true)
                .build();
    }

    // ─── Accounts ────────────────────────────────────────────────────────────────

    private List<Account> seedAccounts() {
        Account admin = accountRepository.save(Account.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .fullName("مدير النظام")
                .email("admin@palestine-transport.ps")
                .phone("+970-59-000-0001")
                .role(Account.Role.ROLE_ADMIN)
                .active(true)
                .build());

        Account driver = accountRepository.save(Account.builder()
                .username("driver1")
                .password(passwordEncoder.encode("driver123"))
                .fullName("محمد أحمد الحسيني")
                .email("driver1@palestine-transport.ps")
                .phone("+970-59-111-2222")
                .role(Account.Role.ROLE_DRIVER)
                .active(true)
                .build());

        Account passenger1 = accountRepository.save(Account.builder()
                .username("passenger1")
                .password(passwordEncoder.encode("pass123"))
                .fullName("فاطمة يوسف عبد الله")
                .email("passenger1@example.ps")
                .phone("+970-59-333-4444")
                .role(Account.Role.ROLE_PASSENGER)
                .active(true)
                .build());

        Account passenger2 = accountRepository.save(Account.builder()
                .username("passenger2")
                .password(passwordEncoder.encode("pass123"))
                .fullName("خالد عمر الناصر")
                .email("passenger2@example.ps")
                .phone("+970-59-555-6666")
                .role(Account.Role.ROLE_PASSENGER)
                .active(true)
                .build());

        log.info("  ✓ Accounts seeded: admin, driver1, passenger1, passenger2");
        return List.of(passenger1, driver, passenger2, admin);
    }

    // ─── Driver ─────────────────────────────────────────────────────────────────

    private void seedDriver(Account driverAccount, Center center) {
        Car car = carRepository.save(Car.builder()
                .plateNumber("34-501-90")
                .make("Toyota")
                .model("Camry")
                .year(2020)
                .capacity(4)
                .color("أبيض")
                .type(Car.CarType.SEDAN)
                .build());

        driverRepository.save(Driver.builder()
                .account(driverAccount)
                .center(center)
                .car(car)
                .licenseNumber("PS-2020-44871")
                .licenseExpiry(LocalDate.of(2026, 12, 31))
                .licenseFilePath(null)   // No file uploaded in seed
                .verified(true)          // Pre-verified for testing
                .available(true)
                .rating(4.8)
                .totalRides(127)
                .latitude(31.9026)       // Ramallah coordinates
                .longitude(35.2034)
                .build());

        log.info("  ✓ Verified driver seeded: driver1 (محمد أحمد الحسيني)");
    }

    // ─── Ride Requests ───────────────────────────────────────────────────────────

    private void seedRideRequests(Account passenger1, Account passenger2) {
        // Pending ride from passenger1
        rideRequestRepository.save(RideRequest.builder()
                .passenger(passenger1)
                .fromLocation("رام الله")
                .toLocation("القدس")
                .pickupAddress("شارع الإرسال، مقابل البنك الوطني")
                .passengerCount(2)
                .quotedPrice(new BigDecimal("10.00"))
                .status(RideRequest.Status.PENDING)
                .scheduledAt(LocalDateTime.now().plusHours(1))
                .notes("من فضلك تعال بسرعة")
                .build());

        // Another pending ride from passenger2
        rideRequestRepository.save(RideRequest.builder()
                .passenger(passenger2)
                .fromLocation("رام الله")
                .toLocation("نابلس")
                .pickupAddress("دوار المنارة، رام الله")
                .passengerCount(1)
                .quotedPrice(new BigDecimal("25.00"))
                .status(RideRequest.Status.PENDING)
                .scheduledAt(LocalDateTime.now().plusHours(2))
                .notes(null)
                .build());

        log.info("  ✓ Sample ride requests seeded: 2 pending rides");
    }
}
