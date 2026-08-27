-- SmartHub schema: bảng nghiệp vụ deliveries & incidents.
-- Bảng vector_store do Spring AI PgVectorStore tự khởi tạo (initialize-schema: true).

CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE IF NOT EXISTS deliveries (
    id            BIGSERIAL PRIMARY KEY,
    tracking_code VARCHAR(50)  UNIQUE NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    hub_code      VARCHAR(20)  NOT NULL,
    status        VARCHAR(30)  NOT NULL,
    cod_amount    DECIMAL(12,2) DEFAULT 0,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS incidents (
    id            BIGSERIAL PRIMARY KEY,
    tracking_code VARCHAR(50) NOT NULL,
    incident_type VARCHAR(50) NOT NULL,
    hub_code      VARCHAR(20) NOT NULL,
    severity      VARCHAR(20) NOT NULL,
    description   TEXT NOT NULL,
    status        VARCHAR(30) DEFAULT 'OPEN',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
