CREATE DATABASE IF NOT EXISTS bd_proiect_bills CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bd_proiect_bills;

-- Ordine inversa crearii: copiii inaintea parintilor
DROP TABLE IF EXISTS
    chat_messages, alerts, budgets, predictions, weather_daily,
    bills, tariffs, readings, contracts, meters,
    houses, utility_types, suppliers, users;

-- =========================================================
-- Tabele fara chei straine
-- =========================================================

CREATE TABLE users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE suppliers (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(255) NOT NULL UNIQUE,
    website    VARCHAR(255),
    phone      VARCHAR(20),
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE utility_types (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    code       VARCHAR(20)  NOT NULL UNIQUE,   -- ELECTRICITY, GAS, WATER
    name       VARCHAR(100) NOT NULL,
    unit       VARCHAR(10)  NOT NULL,          -- kWh, m3
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================================================
-- Casa
-- =========================================================

CREATE TABLE houses (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    name       VARCHAR(100) NOT NULL,
    address    VARCHAR(255),
    latitude   DECIMAL(9,6) NOT NULL,
    longitude  DECIMAL(9,6) NOT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_houses_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================================================
-- Contoare si contracte
-- =========================================================

CREATE TABLE meters (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    house_id        BIGINT       NOT NULL,
    utility_type_id BIGINT       NOT NULL,
    name            VARCHAR(100) NOT NULL,
    mode            VARCHAR(20)  NOT NULL,     -- MANUAL / SMART
    serial_number   VARCHAR(50),
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_meters_mode CHECK (mode IN ('MANUAL', 'SMART')),
    CONSTRAINT fk_meters_house FOREIGN KEY (house_id)
        REFERENCES houses(id) ON DELETE CASCADE,
    CONSTRAINT fk_meters_utility_type FOREIGN KEY (utility_type_id)
        REFERENCES utility_types(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE contracts (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    house_id        BIGINT      NOT NULL,
    supplier_id     BIGINT      NOT NULL,
    utility_type_id BIGINT      NOT NULL,
    client_code     VARCHAR(50),
    start_date      DATE        NOT NULL,
    end_date        DATE,                      -- NULL = contract activ
    created_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_contracts_dates CHECK (end_date IS NULL OR end_date >= start_date),
    CONSTRAINT fk_contracts_house FOREIGN KEY (house_id)
        REFERENCES houses(id) ON DELETE CASCADE,
    CONSTRAINT fk_contracts_supplier FOREIGN KEY (supplier_id)
        REFERENCES suppliers(id),
    CONSTRAINT fk_contracts_utility_type FOREIGN KEY (utility_type_id)
        REFERENCES utility_types(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================================================
-- Citiri, tarife, facturi
-- =========================================================

CREATE TABLE readings (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    meter_id    BIGINT        NOT NULL,
    read_at     DATETIME      NOT NULL,
    index_value DECIMAL(12,3) NOT NULL,
    source      VARCHAR(20)   NOT NULL DEFAULT 'MANUAL',   -- MANUAL / SIMULATED / OCR
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_readings_meter_time UNIQUE (meter_id, read_at),
    CONSTRAINT chk_readings_index CHECK (index_value >= 0),
    CONSTRAINT chk_readings_source CHECK (source IN ('MANUAL', 'SIMULATED', 'OCR')),
    CONSTRAINT fk_readings_meter FOREIGN KEY (meter_id)
        REFERENCES meters(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE tariffs (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    contract_id BIGINT        NOT NULL,
    unit_price  DECIMAL(10,4) NOT NULL,        -- lei / kWh sau lei / m3
    fixed_fee   DECIMAL(10,2) NOT NULL DEFAULT 0,  -- abonament lunar
    vat         DECIMAL(5,2)  NOT NULL DEFAULT 19.00,  -- procent
    valid_from  DATE          NOT NULL,
    valid_to    DATE,                          -- NULL = inca valabil
    source      VARCHAR(20)   NOT NULL DEFAULT 'MANUAL',  -- MANUAL / BILL / AGENT
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_tariffs_dates CHECK (valid_to IS NULL OR valid_to >= valid_from),
    CONSTRAINT chk_tariffs_values CHECK (unit_price >= 0 AND fixed_fee >= 0 AND vat >= 0),
    CONSTRAINT chk_tariffs_source CHECK (source IN ('MANUAL', 'BILL', 'AGENT')),
    CONSTRAINT fk_tariffs_contract FOREIGN KEY (contract_id)
        REFERENCES contracts(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE bills (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    contract_id  BIGINT        NOT NULL,
    period_start DATE          NOT NULL,
    period_end   DATE          NOT NULL,
    consumption  DECIMAL(12,3) NOT NULL,
    unit_price   DECIMAL(10,4) NOT NULL,
    taxes        DECIMAL(10,2) NOT NULL DEFAULT 0,
    total        DECIMAL(10,2) NOT NULL,
    file_path    VARCHAR(500),                 -- PDF / poza incarcata
    source       VARCHAR(20)   NOT NULL DEFAULT 'MANUAL',  -- MANUAL / EXTRACTED
    created_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_bills_period CHECK (period_end >= period_start),
    CONSTRAINT chk_bills_values CHECK (consumption >= 0 AND total >= 0),
    CONSTRAINT chk_bills_source CHECK (source IN ('MANUAL', 'EXTRACTED')),
    CONSTRAINT fk_bills_contract FOREIGN KEY (contract_id)
        REFERENCES contracts(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================================================
-- Vreme si predictii
-- =========================================================

CREATE TABLE weather_daily (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    house_id    BIGINT       NOT NULL,
    date        DATE         NOT NULL,
    temp_avg    DECIMAL(5,2) NOT NULL,
    temp_min    DECIMAL(5,2),
    temp_max    DECIMAL(5,2),
    is_forecast BOOLEAN      NOT NULL DEFAULT FALSE,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_weather_house_date UNIQUE (house_id, date),
    CONSTRAINT fk_weather_house FOREIGN KEY (house_id)
        REFERENCES houses(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE predictions (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    meter_id     BIGINT        NOT NULL,
    period_start DATE          NOT NULL,
    period_end   DATE          NOT NULL,
    value        DECIMAL(12,3) NOT NULL,       -- consum estimat
    low          DECIMAL(12,3) NOT NULL,       -- limita inferioara a intervalului
    high         DECIMAL(12,3) NOT NULL,       -- limita superioara a intervalului
    model        VARCHAR(20)   NOT NULL,       -- REGRESSION / ARX / BASELINE
    created_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_predictions_period CHECK (period_end >= period_start),
    CONSTRAINT chk_predictions_interval CHECK (low <= value AND value <= high),
    CONSTRAINT chk_predictions_model CHECK (model IN ('REGRESSION', 'ARX', 'BASELINE')),
    CONSTRAINT fk_predictions_meter FOREIGN KEY (meter_id)
        REFERENCES meters(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================================================
-- Buget, alerte, chat
-- =========================================================

CREATE TABLE budgets (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    house_id     BIGINT        NOT NULL,
    month        DATE          NOT NULL,       -- mereu ziua 1, ex. 2027-01-01
    amount_limit DECIMAL(10,2) NOT NULL,
    created_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_budgets_house_month UNIQUE (house_id, month),
    CONSTRAINT chk_budgets_month CHECK (DAY(month) = 1),
    CONSTRAINT chk_budgets_amount CHECK (amount_limit > 0),
    CONSTRAINT fk_budgets_house FOREIGN KEY (house_id)
        REFERENCES houses(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE alerts (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    house_id   BIGINT       NOT NULL,
    meter_id   BIGINT,                         -- NULL pentru alertele de buget
    type       VARCHAR(20)  NOT NULL,          -- ANOMALY / BUDGET
    message    VARCHAR(500) NOT NULL,
    is_read    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_alerts_type CHECK (type IN ('ANOMALY', 'BUDGET')),
    CONSTRAINT fk_alerts_house FOREIGN KEY (house_id)
        REFERENCES houses(id) ON DELETE CASCADE,
    CONSTRAINT fk_alerts_meter FOREIGN KEY (meter_id)
        REFERENCES meters(id) ON DELETE CASCADE,
    INDEX idx_alerts_house_created (house_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE chat_messages (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT      NOT NULL,
    role       VARCHAR(20) NOT NULL,           -- USER / ASSISTANT
    content    TEXT        NOT NULL,
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_chat_role CHECK (role IN ('USER', 'ASSISTANT')),
    CONSTRAINT fk_chat_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_chat_user_created (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
