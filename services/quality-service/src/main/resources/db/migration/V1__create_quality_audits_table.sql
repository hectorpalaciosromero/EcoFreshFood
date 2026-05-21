-- V1__create_quality_audits_table.sql
-- EcoFreshFood Quality Service - Traceability Schema (MySQL 8.0)

CREATE TABLE IF NOT EXISTS quality_audits (
    id                     BIGINT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    batch_code             VARCHAR(100)   NOT NULL,
    product_id             BIGINT         NOT NULL,
    product_name           VARCHAR(200)   NOT NULL,
    supplier_name          VARCHAR(200)   NOT NULL,
    origin                 VARCHAR(300)   NOT NULL,
    harvest_date           DATE           NOT NULL,
    reception_date         DATE           NOT NULL,
    temperature_on_arrival DECIMAL(5, 2)  NOT NULL,
    freshness_grade        VARCHAR(20)    NOT NULL,
    quantity_received      INT            NOT NULL,
    quantity_approved      INT            NOT NULL DEFAULT 0,
    quantity_rejected      INT            NOT NULL DEFAULT 0,
    observations           TEXT,
    result                 ENUM('PENDING','APPROVED','REJECTED','PARTIAL') NOT NULL DEFAULT 'PENDING',
    inspector_id           BIGINT         NOT NULL,
    inspector_email        VARCHAR(150)   NOT NULL,
    created_at             DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at            DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_audit_product   ON quality_audits(product_id);
CREATE INDEX idx_audit_result    ON quality_audits(result);
CREATE INDEX idx_audit_batch     ON quality_audits(batch_code);
CREATE INDEX idx_audit_inspector ON quality_audits(inspector_id);

-- Sample audit data (MySQL date arithmetic)
INSERT INTO quality_audits (batch_code, product_id, product_name, supplier_name, origin,
    harvest_date, reception_date, temperature_on_arrival, freshness_grade,
    quantity_received, quantity_approved, quantity_rejected, observations, result,
    inspector_id, inspector_email)
VALUES
('BATCH-2024-001', 1, 'Manzanas Fuji', 'Granja Los Pinos', 'Valle Central, CR',
    DATE_SUB(CURDATE(), INTERVAL 3 DAY), DATE_SUB(CURDATE(), INTERVAL 2 DAY),
    4.5, 'A', 200, 190, 10,
    'Lote en excelente estado. Temperatura optima. 10 unidades descartadas por golpes menores.',
    'APPROVED', 2, 'inspector@ecofreshfood.com'),
('BATCH-2024-002', 3, 'Espinacas Baby', 'Verduras del Norte', 'Zarcero, CR',
    DATE_SUB(CURDATE(), INTERVAL 1 DAY), CURDATE(),
    2.0, 'A', 300, 300, 0,
    'Lote perfecto. Temperatura de cadena de frio mantenida.',
    'APPROVED', 2, 'inspector@ecofreshfood.com');
