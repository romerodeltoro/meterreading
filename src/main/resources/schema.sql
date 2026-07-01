-- Тип enum для типов счетчиков (если понадобится, но в БД необязательно создавать тип)
-- CREATE TYPE meter_type AS ENUM ('ELECTRICITY', 'COLD_WATER', 'HOT_WATER', 'GAS');

-- Таблица счетчиков
CREATE TABLE IF NOT EXISTS meters (
                                      id              UUID            PRIMARY KEY,
                                      type            VARCHAR(20)     NOT NULL,
    name            VARCHAR(100)    NOT NULL,
    serial_number   VARCHAR(50),
    tariff          NUMERIC(10, 2)  NOT NULL,
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW()
    );

-- Таблица показаний
CREATE TABLE IF NOT EXISTS readings (
                                        id              UUID            PRIMARY KEY,
                                        meter_id        UUID            NOT NULL REFERENCES meters(id) ON DELETE CASCADE,
    value           NUMERIC(12, 2)  NOT NULL,
    reading_date    DATE            NOT NULL,
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_meter_date UNIQUE (meter_id, reading_date)
    );

-- Индекс для быстрого поиска показаний по счётчику и дате
CREATE INDEX IF NOT EXISTS idx_readings_meter_date
    ON readings(meter_id, reading_date);