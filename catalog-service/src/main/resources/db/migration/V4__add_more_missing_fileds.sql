
ALTER TABLE products
    ADD COLUMN IF NOT EXISTS description VARCHAR(255),
    ADD COLUMN IF NOT EXISTS thumbnail_url VARCHAR(255),
    ADD COLUMN IF NOT EXISTS status VARCHAR(24);


UPDATE products SET status = 'ACTIVE' WHERE status IS NULL;


ALTER TABLE products ALTER COLUMN status SET NOT NULL;


CREATE UNIQUE INDEX IF NOT EXISTS idx_products_sku ON products (sku);
CREATE INDEX IF NOT EXISTS idx_products_category ON products (category);
CREATE INDEX IF NOT EXISTS idx_products_status ON products (status);
