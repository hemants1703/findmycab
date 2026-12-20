# FindMyCab — Geo-Spatial Cab Dispatch & Surge Pricing Engine

## 1. Tech Stack & Project Constraints
- **Project & Package:** `findmycab` | Base package: `tech.hemantsharma.findmycab`
- **Runtime & Framework:** Java 25, Spring Boot 4.2, Maven, Lombok (`@RequiredArgsConstructor` constructor injection; never use field `@Autowired`).
- **Database & Migrations:** Local Docker PostgreSQL 17 + Flyway (`src/main/resources/db/migration/`). `spring.jpa.hibernate.ddl-auto` must stay `validate`.
- **In-Memory Store:** Local Docker Redis 7 via `spring-boot-starter-data-redis` (`StringRedisTemplate` / `RedisTemplate`) for geospatial indexing, request idempotency, and surge demand counters.
- **Security & Docs:** Stateless JWT (`jjwt` 0.12.6) + BCrypt + `@PreAuthorize`, `springdoc-openapi-starter-webmvc-ui` (`/swagger-ui.html`).
- **Scope:** 100% headless REST API backend (zero frontend).

## 2. Package-by-Feature Architecture
Never use horizontal top-level packages (`controllers/`, `services/`, `repositories/`). Organize strictly by feature:
- `tech.hemantsharma.findmycab.auth`: `User`, `Role` (`RIDER`, `DRIVER`), `JwtService`, `JwtAuthenticationFilter`, `AuthController`, `AuthService`, auth DTO records.
- `tech.hemantsharma.findmycab.driver`: `Driver` (`@Version`), `DriverStatus` (`OFFLINE`, `AVAILABLE`, `BUSY`), `Cab` interface, `CabType` (`MINI`, `SEDAN`, `SUV`), `CabFactory`, `DriverController`, `DriverGeoService`, driver DTO records.
- `tech.hemantsharma.findmycab.ride`: `Trip`, `RideStatus`, `TripState` interface (`RequestedState`, `AcceptedState`, `InProgressState`, `CompletedState`, `CancelledState`), `PricingStrategy` interface (`RegularPricingStrategy`, `SurgePricingStrategy`), `HaversineUtil`, `TripController`, `TripService`, ride DTO records.
- `tech.hemantsharma.findmycab.common`: `SecurityConfig`, `RedisConfig`, `OpenApiConfig`, `GlobalExceptionHandler` (`@RestControllerAdvice`), `ApiErrorResponse` record, custom unchecked domain exceptions.

## 3. PostgreSQL Schema (`V1__init_schema.sql`)
1. **`users`**: `id` (`UUID` PK), `email` (`VARCHAR(255)` UNIQUE NOT NULL), `password_hash` (`VARCHAR(255)` NOT NULL), `full_name` (`VARCHAR(150)` NOT NULL), `role` (`VARCHAR(20)` NOT NULL: `RIDER` | `DRIVER`), `created_at` (`TIMESTAMPTZ`).
2. **`drivers`**: `id` (`UUID` PK), `user_id` (`UUID` UNIQUE FK -> `users.id`), `vehicle_number` (`VARCHAR(30)` UNIQUE NOT NULL), `cab_type` (`VARCHAR(20)` NOT NULL: `MINI` | `SEDAN` | `SUV`), `status` (`VARCHAR(20)` NOT NULL: `OFFLINE` | `AVAILABLE` | `BUSY`), `version` (`BIGINT` NOT NULL DEFAULT 0, mapped to JPA `@Version`), `created_at` (`TIMESTAMPTZ`).
3. **`rides`**: `id` (`UUID` PK), `rider_id` (`UUID` FK -> `users.id`), `driver_id` (`UUID` nullable FK -> `drivers.id`), `pickup_lat` (`DOUBLE PRECISION`), `pickup_lng` (`DOUBLE PRECISION`), `drop_lat` (`DOUBLE PRECISION`), `drop_lng` (`DOUBLE PRECISION`), `distance_km` (`NUMERIC(8,2)`), `fare_amount` (`NUMERIC(10,2)`), `surge_multiplier` (`NUMERIC(4,2)`), `status` (`VARCHAR(30)` NOT NULL), `created_at` (`TIMESTAMPTZ`), `updated_at` (`TIMESTAMPTZ`).

## 4. Redis Key Conventions & Data Split
- **Geospatial Driver Index:** `drivers:geo:{cabType}` (e.g., `drivers:geo:SEDAN`), member = `driverId.toString()`.
  - Going online / updating GPS (`PUT /api/v1/drivers/location`): calls `GEOADD` and sets `Driver.status = AVAILABLE`.
  - Becoming `BUSY` or `OFFLINE`: removes driver from `drivers:geo:{cabType}` via `ZREM` / `opsForGeo().remove(...)`.
  - Matching query: `GEOSEARCH` within **3.0 km** radius sorted ascending by distance (`Sort.Direction.ASC`).
- **Booking Idempotency:** `idempotency:ride:{riderId}:{idempotencyKey}` using `setIfAbsent` with TTL so network retries never double-book.
- **Surge Demand Counter:** `demand:zone:{geohash}` with short TTL; when active requests exceed threshold, `PricingStrategy` switches from `RegularPricingStrategy` to `SurgePricingStrategy` (e.g., `1.4x`).

## 5. Core LLD & Domain Rules
- **Cab & Factory:** `CabType` enum defines categories (`MINI`, `SEDAN`, `SUV`). `Cab` interface exposes `getBaseFare()` and `getPerKmFare()`, instantiated centrally via `CabFactory.createCab(CabType, vehicleNumber)`.
- **Fare Math:** Always use `BigDecimal` (convert `double` via `BigDecimal.valueOf(...)`) and round final currency to 2 decimal places using `RoundingMode.HALF_UP`.
- **Stateless Fare Estimate (`GET /api/v1/rides/estimate`):** Pure read-only Haversine + Redis supply/demand check—never persists a `Trip` or locks a `Driver` during fare lookup.
- **Concurrent Dispatch (`POST /api/v1/rides/book`):** Iterates nearest candidates from `GEOSEARCH` and claims a driver by transitioning `AVAILABLE` -> `BUSY` in PostgreSQL. Catches `ObjectOptimisticLockingFailureException` (`@Version`) on concurrent collisions and falls back to the next nearest candidate; throws `NoDriversAvailableException` (`409 Conflict`) if exhausted.
- **Trip State Machine:** `REQUESTED` -> `DRIVER_ASSIGNED` -> `IN_PROGRESS` -> `COMPLETED` (`CANCELLED` allowed only from `REQUESTED` or `DRIVER_ASSIGNED`). Completion or cancellation releases `Driver.status` back to `AVAILABLE`.

## 6. REST API Endpoints
- `POST /api/v1/auth/register` & `POST /api/v1/auth/login` (Public; registering a `DRIVER` atomically creates `User` + `Driver` with `status = OFFLINE`).
- `PUT /api/v1/drivers/location` (`DRIVER` role via JWT; updates Redis GEO + sets `AVAILABLE`).
- `GET /api/v1/rides/estimate` (`RIDER` role; returns distance + live regular/surge fare estimate).
- `POST /api/v1/rides/book` (`RIDER` role; requires `Idempotency-Key` header, runs 3 km `GEOSEARCH` + `@Version` driver claim, persists `Trip`).
- `GET /api/v1/rides/{tripId}` & `GET /api/v1/rides/history` (Authenticated; paginated with `Pageable`).
- `PATCH /api/v1/rides/{tripId}/accept`, `/start`, `/complete`, `/cancel` (Enforces `TripState` transitions).

## 7. Build & Verification Roadmap
1. **Day 1:** Docker Compose (Postgres 17 + Redis 7) + Flyway `V1__init_schema.sql` + clean app boot.
2. **Day 2:** `auth` package (JWT filter, `SecurityConfig`, `RIDER`/`DRIVER` registration + auto-created `Driver` profile).
3. **Day 3:** `driver` package (`PUT /drivers/location` with Redis `GEOADD` + Swagger verification using Kolkata coordinates such as Salt Lake Sector V `22.5726, 88.4310`).
4. **Day 4:** `CabFactory` + `PricingStrategy` (`RegularPricingStrategy` vs `SurgePricingStrategy` + Haversine) + `GET /rides/estimate`.
5. **Day 5:** `POST /rides/book` (Redis `Idempotency-Key` + `GEOSEARCH` + `@Version` optimistic locking fallback).
6. **Day 6:** `PATCH /rides/{tripId}/accept`, `/start`, `/complete`, `/cancel` state machine + paginated `GET /rides/history`.
7. **Day 7:** 5 JUnit 5 + Mockito unit tests + 1 multi-threaded `ExecutorService` + `CountDownLatch` test (20 concurrent riders competing for 1 nearby driver -> exactly 1 succeeds, 19 fail cleanly without double-booking).
8. **Day 8:** Public `README.md` with architecture diagram + curl demo, push to GitHub, and update resume.