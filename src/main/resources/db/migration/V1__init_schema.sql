CREATE TABLE users (
    id            UUID PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(150) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE drivers (
    id             UUID PRIMARY KEY,
    user_id        UUID        NOT NULL UNIQUE REFERENCES users (id) ON DELETE CASCADE,
    vehicle_number VARCHAR(30) NOT NULL UNIQUE,
    cab_type       VARCHAR(20) NOT NULL,
    status         VARCHAR(20) NOT NULL DEFAULT 'OFFLINE',
    version        BIGINT      NOT NULL DEFAULT 0,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE trips (
    id               UUID PRIMARY KEY,
    rider_id         UUID             NOT NULL REFERENCES users (id),
    driver_id        UUID REFERENCES drivers (id),
    pickup_lat       DOUBLE PRECISION NOT NULL,
    pickup_lng       DOUBLE PRECISION NOT NULL,
    drop_lat         DOUBLE PRECISION NOT NULL,
    drop_lng         DOUBLE PRECISION NOT NULL,
    distance_km      NUMERIC(8, 2)    NOT NULL,
    fare_amount      NUMERIC(10, 2)   NOT NULL,
    surge_multiplier NUMERIC(4, 2)    NOT NULL DEFAULT 1.00,
    status           VARCHAR(30)      NOT NULL,
    created_at       TIMESTAMPTZ      NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ      NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_drivers_status_cab_type ON drivers (status, cab_type);
CREATE INDEX idx_trips_rider_created ON trips (rider_id, created_at DESC);
CREATE INDEX idx_trips_driver_created ON trips (driver_id, created_at DESC);