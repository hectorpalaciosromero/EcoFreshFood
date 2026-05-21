-- V1__create_products_table.sql
-- EcoFreshFood Product Service - Initial Schema (MySQL 8.0)

CREATE TABLE IF NOT EXISTS categories (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    icon_url    VARCHAR(300),
    active      TINYINT(1)   NOT NULL DEFAULT 1,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS products (
    id               BIGINT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name             VARCHAR(200)   NOT NULL,
    description      TEXT,
    price            DECIMAL(10, 2) NOT NULL CHECK (price >= 0),
    unit             VARCHAR(50)    NOT NULL DEFAULT 'kg',
    image_url        VARCHAR(500),
    category_id      BIGINT,
    status           ENUM('PENDING_REVIEW','APPROVED','REJECTED','OUT_OF_STOCK') NOT NULL DEFAULT 'PENDING_REVIEW',
    stock_quantity   INT            NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
    origin           VARCHAR(200),
    supplier_name    VARCHAR(200),
    harvest_date     DATE,
    expiry_date      DATE,
    quality_audit_id BIGINT,
    created_at       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES categories(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_product_status   ON products(status);
CREATE INDEX idx_product_category ON products(category_id);
CREATE INDEX idx_product_supplier ON products(supplier_name);
CREATE INDEX idx_product_expiry   ON products(expiry_date);

-- Seed categories
INSERT INTO categories (name, description, icon_url) VALUES
('Frutas',   'Frutas frescas de temporada',        '/icons/fruits.svg'),
('Verduras', 'Verduras y hortalizas frescas',      '/icons/vegetables.svg'),
('Lacteos',  'Leche, quesos y derivados lacteos',  '/icons/dairy.svg'),
('Carnes',   'Carnes frescas de primera calidad',  '/icons/meat.svg'),
('Cereales', 'Granos, cereales y legumbres',       '/icons/grains.svg');

-- Seed products (initially APPROVED for demo)
-- NOTE: MySQL uses DATE_SUB(CURDATE(), INTERVAL N DAY) — not CURRENT_DATE - N
INSERT INTO products (name, description, price, unit, category_id, status, stock_quantity, origin, supplier_name, harvest_date)
VALUES
('Manzanas Fuji',    'Manzanas rojas extra dulces',          2.50, 'kg',   1, 'APPROVED', 150, 'Valle Central, CR', 'Granja Los Pinos',   DATE_SUB(CURDATE(), INTERVAL 2 DAY)),
('Fresas Organicas', 'Fresas 100% organicas sin pesticidas', 4.99, '250g', 1, 'APPROVED',  80, 'Cartago, CR',       'Finca El Roble',     DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
('Espinacas Baby',   'Espinacas baby lavadas y listas',      1.99, '200g', 2, 'APPROVED', 200, 'Zarcero, CR',       'Verduras del Norte', CURDATE()),
('Tomates Cherry',   'Tomates cherry maduros en rama',       3.20, '500g', 2, 'APPROVED', 120, 'San Carlos, CR',    'Invernadero Alfa',   DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
('Leche Entera',     'Leche entera pasteurizada 1L',         1.20, 'L',    3, 'APPROVED', 300, 'Dos Pinos, CR',     'Coop. Dos Pinos',    CURDATE()),
('Pechuga de Pollo', 'Pechuga fresca de pollo sin hueso',   5.80, 'kg',   4, 'APPROVED',  60, 'San Jose, CR',      'Avicola Nacional',   CURDATE()),
('Arroz Integral',   'Arroz integral 100% natural',          2.10, 'kg',   5, 'APPROVED', 500, 'Guanacaste, CR',    'Arrocera del Norte', DATE_SUB(CURDATE(), INTERVAL 5 DAY));
