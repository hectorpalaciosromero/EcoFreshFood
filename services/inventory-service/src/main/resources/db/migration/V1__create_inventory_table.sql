-- V1__create_inventory_table.sql
-- EcoFreshFood Inventory Service - Stock Management Schema (MySQL 8.0)

CREATE TABLE IF NOT EXISTS inventory_items (
    id               BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    product_id       BIGINT       NOT NULL UNIQUE,
    product_name     VARCHAR(200) NOT NULL,
    quantity_on_hand INT          NOT NULL DEFAULT 0 CHECK (quantity_on_hand >= 0),
    reorder_level    INT          NOT NULL DEFAULT 10,
    max_capacity     INT          NOT NULL DEFAULT 1000,
    warehouse_zone   VARCHAR(50),
    updated_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS stock_movements (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    product_id    BIGINT       NOT NULL,
    movement_type VARCHAR(20)  NOT NULL COMMENT 'INBOUND, OUTBOUND, ADJUSTMENT',
    quantity      INT          NOT NULL,
    reason        VARCHAR(200),
    order_ref     VARCHAR(50),
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_inventory_product   ON inventory_items(product_id);
CREATE INDEX idx_stock_movement_pid  ON stock_movements(product_id);
CREATE INDEX idx_stock_movement_date ON stock_movements(created_at);
