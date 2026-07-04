CREATE TABLE IF NOT EXISTS meters (
                                      id              UUID            PRIMARY KEY,
                                      type            VARCHAR(20)     NOT NULL,
    name            VARCHAR(100)    NOT NULL,
    serial_number   VARCHAR(50),
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW()
    );

CREATE TABLE IF NOT EXISTS tariff_history (
                                              id                      UUID            PRIMARY KEY,
                                              meter_id                UUID            NOT NULL REFERENCES meters(id) ON DELETE CASCADE,
    tariff                  NUMERIC(10, 2),
    water_disposal_tariff   NUMERIC(10, 2),
    start_date              DATE            NOT NULL,
    is_default              BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at              TIMESTAMP       NOT NULL DEFAULT NOW()
    );

CREATE TABLE IF NOT EXISTS readings (
                                        id              UUID            PRIMARY KEY,
                                        meter_id        UUID            NOT NULL REFERENCES meters(id) ON DELETE CASCADE,
    value           NUMERIC(12, 2)  NOT NULL,
    consumption     NUMERIC(12, 2),
    tariff          NUMERIC(10, 2),
    cost            NUMERIC(12, 2),
    reading_date    DATE            NOT NULL,
    tariff_id       UUID            REFERENCES tariff_history(id),
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_meter_date UNIQUE (meter_id, reading_date)
    );

CREATE INDEX IF NOT EXISTS idx_readings_meter_date
    ON readings(meter_id, reading_date);
CREATE INDEX IF NOT EXISTS idx_tariff_history_meter_date
    ON tariff_history(meter_id, start_date);
CREATE UNIQUE INDEX IF NOT EXISTS idx_tariff_default
    ON tariff_history(meter_id, is_default) WHERE is_default = TRUE;