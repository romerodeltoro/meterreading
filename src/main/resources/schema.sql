CREATE TABLE IF NOT EXISTS meters (
                                      id              UUID            PRIMARY KEY,
                                      type            VARCHAR(20)     NOT NULL,
    name            VARCHAR(100)    NOT NULL,
    serial_number   VARCHAR(50),
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW()
    );

CREATE TABLE IF NOT EXISTS tariff_history (
                                              id              UUID            PRIMARY KEY,
                                              meter_id        UUID            NOT NULL REFERENCES meters(id) ON DELETE CASCADE,
    tariff          NUMERIC(10, 2)  NOT NULL,
    start_date      DATE            NOT NULL,
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW()
    );

CREATE TABLE IF NOT EXISTS readings (
                                        id              UUID            PRIMARY KEY,
                                        meter_id        UUID            NOT NULL REFERENCES meters(id) ON DELETE CASCADE,
    value           NUMERIC(12, 2)  NOT NULL,
    reading_date    DATE            NOT NULL,
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_meter_date UNIQUE (meter_id, reading_date)
    );

CREATE INDEX IF NOT EXISTS idx_readings_meter_date
    ON readings(meter_id, reading_date);

CREATE INDEX IF NOT EXISTS idx_tariff_history_meter_date
    ON tariff_history(meter_id, start_date);