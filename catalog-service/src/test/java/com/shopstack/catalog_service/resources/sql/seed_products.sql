
INSERT INTO products (sku, name, brand, category, price, stock, status)
VALUES
('SKU-IT-1001', 'Wireless Mouse', 'Logi', 'Peripherals', 899.00, 50, 'ACTIVE'),
('SKU-IT-1002', 'Mechanical Keyboard', 'KeyChron', 'Peripherals', 5499.00, 25, 'ACTIVE')
ON CONFLICT (sku) DO NOTHING;
