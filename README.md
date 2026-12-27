# FindMyCab: Cab Dispatch API

A ride-booking backend that finds the nearest available driver, stops two riders
from booking the same one, and raises fares when demand is higher than supply.

**Java 25 · Spring Boot 4.2 · PostgreSQL 17 · Redis 7 · Spring Security (JWT) · Flyway · Docker · Testcontainers**

## Highlights

- **Nearest-driver search:** Redis `GEOSEARCH` finds up to 10 drivers within 3 km, nearest first.
- **No double booking:** each driver is claimed with JPA optimistic locking (`@Version`).
  If another rider gets there first, the next nearest driver is tried.
- **Proven under load:** in a test with 20 riders booking 1 driver at the same moment,
  exactly 1 succeeds.
- **Surge pricing:** fares rise when booking demand in an area is higher than driver supply.
- **Safe ride lifecycle:** the State pattern blocks invalid moves, such as cancelling a completed ride.
- **Security:** stateless JWT login, BCrypt passwords, rider and driver roles, and ownership checks on every ride.

## Architecture

```mermaid
flowchart TD
  Client --> JWT[JWT filter]
  JWT --> Auth[AuthService]
  JWT --> Driver[DriverGeoService]
  JWT --> Ride[RideService]
  Ride --> Demand[DemandService]
  Ride --> Pricing[PricingStrategy: regular or surge]
  Ride --> Claim[DriverClaimService]
  Auth --> PG[(PostgreSQL)]
  Driver --> PG
  Driver --> Redis[(Redis)]
  Ride --> Redis
  Ride --> PG
  Demand --> Redis
  Claim --> PG
```

**Redis suggests drivers, and PostgreSQL decides who gets one.** If Redis is slightly out of
date, the claim in PostgreSQL still rejects a driver who is already taken.

## How a booking works

```mermaid
sequenceDiagram
  participant R as Rider
  participant A as API
  participant C as Redis
  participant P as PostgreSQL
  R->>A: POST /rides/book
  A->>C: Add 1 to the demand counter
  A->>C: Find drivers within 3 km
  A->>P: Keep only AVAILABLE drivers
  A->>A: Calculate the fare
  loop Nearest driver first
    A->>P: Claim driver and save ride in one transaction
    Note over A,P: If the version changed, try the next driver
  end
  A->>C: Remove driver from the map
  A-->>R: Ride details
```

PostgreSQL partial unique indexes add a second layer of protection: a rider or driver can have
only one active ride.

## Ride lifecycle

```mermaid
stateDiagram-v2
  [*] --> ACCEPTED: Rider books
  ACCEPTED --> IN_PROGRESS: Driver starts
  ACCEPTED --> CANCELLED: Rider or driver cancels
  IN_PROGRESS --> COMPLETED: Driver completes
  COMPLETED --> [*]
  CANCELLED --> [*]
```

Completing or cancelling a ride makes the driver available again.

## Pricing

| Cab | Base fare | Per km | Surge multiplier (on the per-km part) |
|---|---|---|---|
| Mini | ₹40 | ₹10 | 1.5x |
| Sedan | ₹60 | ₹12 | 2.0x |
| SUV | ₹90 | ₹15 | 2.5x |

Surge applies when an area has at least 5 booking attempts in the current 5-minute window,
**and** at least 2 attempts per available driver nearby.

## Design decisions

| Decision | Why | Trade-off |
|---|---|---|
| Optimistic locking | Clashes are rare, so drivers aren't locked while being read | The losing request must try another driver |
| One transaction per driver | A failed claim doesn't affect the next attempt | Needs a separate service class |
| Demand counted on booking only | Checking a price never raises it | Ignores riders who only check prices |
| Fixed 5-minute demand window | Simple, and old counters expire on their own | Demand resets when a new window starts |
| Straight-line distance | Needs no paid maps API | Shorter than the real road distance |

## API

All paths start with `/api/v1`.

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/auth/register` | Public | Register a rider or driver |
| POST | `/auth/login` | Public | Get a JWT |
| GET | `/users/me` | Any logged-in user | View your own account |
| GET | `/drivers/me` | Driver | View profile and status |
| PATCH | `/drivers/status` | Driver | Go online or offline |
| PUT | `/drivers/location` | Driver | Update GPS location |
| GET | `/rides/estimate` | Rider | Get a regular or surge fare |
| POST | `/rides/book` | Rider | Book the nearest driver |
| GET | `/rides/history` | Rider or driver | List your own rides, in pages |
| GET | `/rides/{rideId}` | The ride's rider or driver | View a ride |
| PATCH | `/rides/{rideId}/start` | The ride's driver | Start the ride |
| PATCH | `/rides/{rideId}/complete` | The ride's driver | Complete the ride |
| PATCH | `/rides/{rideId}/cancel` | The ride's rider or driver | Cancel before it starts |

## Run it locally

You need Java 25 and Docker.

```bash
git clone https://github.com/hemants1703/findmycab.git
cd findmycab
docker compose up -d

export PG_DATABASE=findmycab PG_USERNAME=findmycab PG_PASSWORD=findmycab_secret
export JWT_SECRET=$(openssl rand -base64 32)
./mvnw spring-boot:run
```

Flyway creates the tables on startup. Swagger UI: http://localhost:8080/swagger-ui.html

## Try it

1. Register a `DRIVER` and a `RIDER` with `POST /auth/register`. The driver also needs a
   `cabType` and `vehicleNumber`.
2. As the driver, set the status to `AVAILABLE`, then send a location:

```json
{ "latitude": 22.5713, "longitude": 88.4220 }
```

3. As the rider, book a trip from Salt Lake Sector V to Kolkata Airport:

```json
{
  "pickupLatitude": 22.5726,
  "pickupLongitude": 88.4310,
  "dropoffLatitude": 22.6547,
  "dropoffLongitude": 88.4467,
  "cabType": "SEDAN"
}
```

Response (IDs and timestamp left out):

```json
{
  "cabType": "SEDAN",
  "distanceKm": 9.27,
  "fareAmount": 171.24,
  "surgeMultiplier": 1,
  "state": "ACCEPTED"
}
```

4. As the driver, start the ride and then complete it.

## Tests

```bash
./mvnw test
```

Docker must be running, because Testcontainers starts real PostgreSQL and Redis containers.

- **Concurrency test:** 20 riders book 1 driver at the same moment. Exactly 1 booking succeeds
  and 19 are rejected.
- **Unit tests:** regular fare, surge fare, and blocking the cancellation of a completed ride.

## Project structure

```
auth/     registration, login, JWT, security config
user/     user accounts
driver/   driver status and live location
cab/      cab types and rates (Factory pattern)
ride/     booking, driver claims, demand, pricing (Strategy pattern), ride states (State pattern)
common/   error handling
```