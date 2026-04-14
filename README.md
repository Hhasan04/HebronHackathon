# 🇵🇸 فلسطين ترانسبورت — Palestine Transport MVP

> Transport & Booking Management System for Palestine  
> Built with Spring Boot 3.3 · Java 21 · PostgreSQL · JWT · Arabic/English i18n

---

## 🚀 Quick Start

### Prerequisites
- Java 21+
- Maven 3.9+
- Docker & Docker Compose (for PostgreSQL)

---

### Step 1 — Start PostgreSQL

```bash
# Start only the database
docker compose up postgres -d

# Optional: Start with pgAdmin (http://localhost:5050)
docker compose --profile tools up -d
```

**pgAdmin login:** `admin@palestine-transport.ps` / `admin123`

---

### Step 2 — Run the Application

```bash
mvn spring-boot:run
```

Or build and run the JAR:
```bash
mvn clean package -DskipTests
java -jar target/mvp-1.0.0.jar
```

App starts at: **http://localhost:8080**

---

### Step 3 — Verify Startup

You should see in the logs:
```
╔═══════════════════════════════════════════════════╗
║   🇵🇸  فلسطين ترانسبورت - Palestine Transport    ║
║       Transport & Booking Management System        ║
║          Running on http://localhost:8080           ║
╚═══════════════════════════════════════════════════╝
✅ Seed data loaded successfully.
  Test Accounts:
  admin       / admin123    → ROLE_ADMIN
  driver1     / driver123   → ROLE_DRIVER  (verified)
  passenger1  / pass123     → ROLE_PASSENGER
  passenger2  / pass123     → ROLE_PASSENGER
```

---

## 🔑 Test Accounts

| Username    | Password    | Role              | Notes                  |
|-------------|-------------|-------------------|------------------------|
| `admin`     | `admin123`  | `ROLE_ADMIN`      | Full system access     |
| `driver1`   | `driver123` | `ROLE_DRIVER`     | Pre-verified driver    |
| `passenger1`| `pass123`   | `ROLE_PASSENGER`  | فاطمة يوسف             |
| `passenger2`| `pass123`   | `ROLE_PASSENGER`  | خالد عمر               |

---

## 📬 Postman

Import `Palestine-Transport.postman_collection.json` into Postman.

**Auto-login flow:**  
Run any **Login** request → token is automatically saved to `{{token}}` → all subsequent requests use it.

**Language:**  
Change the `lang` collection variable to `ar` (Arabic) or `en` (English).

---

## 🌐 API Endpoints

### Public
| Method | URL | Description |
|--------|-----|-------------|
| GET    | `/api/config` | Palestinian theme + i18n config |
| POST   | `/api/auth/login` | Login → returns JWT |
| POST   | `/api/auth/register` | Register new account |

### Authenticated
| Method | URL | Role | Description |
|--------|-----|------|-------------|
| GET | `/api/auth/me` | Any | Current user profile |
| GET | `/api/centers` | Any | All active centers |
| GET | `/api/centers/{id}` | Any | Center details |
| GET | `/api/drivers/verified` | Any | Verified drivers |
| GET | `/api/bookings/routes` | Any | Route prices (ILS) |
| GET | `/api/bookings/routes/price?from=X&to=Y` | Any | Specific route price |

### Passenger
| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/bookings/rides` | Create ride request |
| GET  | `/api/bookings/rides/my` | My ride history |
| POST | `/api/bookings/rides/{id}/cancel` | Cancel ride |
| GET  | `/api/bookings/my` | My booking history |
| POST | `/api/bookings/{id}/rate` | Rate a booking |

### Driver
| Method | URL | Description |
|--------|-----|-------------|
| POST  | `/api/drivers/register` | Create driver profile |
| POST  | `/api/drivers/license/upload` | Upload license (multipart) |
| GET   | `/api/drivers/me` | My driver profile |
| PATCH | `/api/drivers/availability` | Update availability + location |
| GET   | `/api/bookings/rides/pending` | View pending rides |
| POST  | `/api/bookings/rides/{id}/accept` | Accept a ride *(verified only)* |
| POST  | `/api/bookings/rides/{id}/complete` | Complete a ride |

### Admin
| Method | URL | Description |
|--------|-----|-------------|
| GET   | `/api/admin/dashboard` | System stats |
| GET   | `/api/admin/accounts` | All accounts |
| GET   | `/api/admin/drivers` | All drivers |
| PATCH | `/api/admin/drivers/{id}/verify?verified=true` | Verify driver |
| POST  | `/api/centers` | Create transport center |

---

## 🌍 Internationalization

Set the `Accept-Language` header to switch languages:

```
Accept-Language: ar   ← Arabic (default)  العربية
Accept-Language: en   ← English
```

Example Arabic error:
```json
{ "success": false, "message": "اسم المستخدم أو كلمة المرور غير صحيحة" }
```

Example English error:
```json
{ "success": false, "message": "Invalid username or password" }
```

---

## 📁 File Uploads

- Driver license files are stored at `./uploads/licenses/`
- Served at: `http://localhost:8080/uploads/licenses/{filename}`
- Allowed types: JPEG, PNG, PDF
- Max size: **5 MB**

---

## 🎨 Palestinian Theme

```
GET /api/config
```

```json
{
  "appName": "فلسطين ترانسبورت",
  "supportedLanguages": ["en", "ar"],
  "defaultLanguage": "ar",
  "currency": "ILS",
  "currencySymbol": "₪",
  "theme": {
    "primaryColor": "#149954",
    "secondaryColor": "#E4312B",
    "accentColor": "#000000",
    "flagEmoji": "🇵🇸",
    "name": "Palestine"
  }
}
```

---

## 🗄️ Database

| Setting       | Value                  |
|---------------|------------------------|
| Host          | `localhost:5432`       |
| Database      | `palestine_transport`  |
| Username      | `transport_user`       |
| Password      | `transport_pass`       |
| DDL auto      | `update`               |

---

## 🏗️ Project Structure

```
src/main/java/com/transport/mvp/
├── MvpApplication.java
├── config/
│   ├── JwtConfig.java          ← JWT properties
│   ├── JwtUtil.java            ← Token generate/validate
│   ├── SecurityConfig.java     ← Spring Security + JWT filter
│   ├── WebConfig.java          ← CORS + static file serving
│   ├── JpaConfig.java          ← JPA auditing
│   └── I18nConfig.java         ← Arabic/English locale resolver
├── controller/
│   ├── AuthController.java
│   ├── BookingController.java
│   ├── CenterController.java
│   ├── DriverController.java
│   ├── AdminController.java
│   └── ConfigController.java   ← Palestinian theme endpoint
├── dto/
│   ├── auth/AuthDtos.java
│   ├── booking/BookingDtos.java
│   └── driver/DriverDtos.java
├── model/
│   ├── Account.java            ← Users (PASSENGER, DRIVER, ADMIN)
│   ├── Center.java             ← Transport centers
│   ├── Car.java                ← Vehicles
│   ├── Driver.java             ← Driver profiles
│   ├── RideRequest.java        ← Passenger ride requests
│   ├── Booking.java            ← Confirmed bookings
│   └── RoutePrice.java         ← Route pricing (ILS)
├── repository/                 ← Spring Data JPA repositories
├── service/
│   ├── AuthService.java
│   ├── BookingService.java
│   ├── CenterService.java
│   ├── DriverService.java
│   └── impl/                   ← Service implementations
└── util/
    ├── ApiResponse.java        ← Standardized response wrapper
    ├── DataSeeder.java         ← Seed data on startup
    ├── FileStorageUtil.java    ← Local license file storage
    └── GlobalExceptionHandler.java ← Localized error messages
```
