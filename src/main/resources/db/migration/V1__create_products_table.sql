CREATE SCHEMA IF NOT EXISTS aics;
SET search_path TO aics;

CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    handle VARCHAR(255),
    vendor VARCHAR(255),
    product_type VARCHAR(255),
    price NUMERIC(10, 2),
    compare_at_price NUMERIC(10, 2),
    description TEXT,
    featured_image VARCHAR(500),
    variants JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_products_title ON products(title);
CREATE INDEX idx_products_vendor ON products(vendor);