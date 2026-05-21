-- ============================================
-- SQL Script for Product Management System
-- Run this in MySQL Workbench or MySQL CLI
-- ============================================

-- Step 1: Create database
CREATE DATABASE IF NOT EXISTS product_db;
USE product_db;

-- Step 2: Create products table
CREATE TABLE IF NOT EXISTS products (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    sku         VARCHAR(100) UNIQUE,
    category    VARCHAR(100) NOT NULL,
    price       DOUBLE NOT NULL,
    stock       INT NOT NULL DEFAULT 0,
    description VARCHAR(500),
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Step 3: Insert sample data
INSERT INTO products (name, sku, category, price, stock, description) VALUES
('Wireless Headphones',   'EL-001', 'Electronics', 2499.00,  45, 'Bluetooth 5.0, 30hr battery, noise cancellation'),
('USB-C Hub 7-in-1',      'EL-002', 'Electronics', 1899.00,   8, 'HDMI, USB 3.0 x3, SD card, PD charging'),
('Mechanical Keyboard',   'EL-003', 'Electronics', 3499.00,   0, 'TKL layout, Cherry MX Red switches, RGB'),
('Smart Watch Series 5',  'EL-004', 'Electronics', 8999.00,  12, 'Heart rate, GPS, waterproof, 7-day battery'),
('Running T-Shirt',       'CL-001', 'Clothing',     599.00, 120, 'Moisture-wicking polyester, sizes S-XXL'),
('Denim Jacket',          'CL-002', 'Clothing',    1799.00,   5, 'Classic fit, 100% cotton denim'),
('Yoga Pants Premium',    'CL-003', 'Clothing',     899.00,  34, 'High waist, 4-way stretch fabric'),
('Desk Lamp LED',         'HM-001', 'Home',         749.00,  22, '5 color modes, touch control, USB charging port'),
('Ceramic Mug Set of 4',  'HM-002', 'Home',         399.00,  60, 'Dishwasher safe, 350ml capacity'),
('Bamboo Cutting Board',  'HM-003', 'Home',         299.00,   7, 'Eco-friendly, anti-bacterial surface'),
('Yoga Mat Premium',      'SP-001', 'Sports',       999.00,  18, '6mm thick, non-slip, carry strap included'),
('Resistance Bands Set',  'SP-002', 'Sports',       449.00,  55, '5 resistance levels, latex-free'),
('Jump Rope Speed',       'SP-003', 'Sports',       349.00,   3, 'Ball bearings, adjustable cable, foam handles'),
('Whey Protein 1kg',      'FD-001', 'Food',        1499.00,  30, 'Chocolate flavor, 24g protein per serving'),
('Green Tea 100 bags',    'FD-002', 'Food',         299.00,  80, 'Organic, individually wrapped'),
('Java Programming Book', 'BK-001', 'Books',        599.00,  20, 'Complete guide for beginners to advanced'),
('Spring Boot in Action', 'BK-002', 'Books',        799.00,  15, 'Practical guide to Spring Boot 3.x');

-- Verify data
SELECT * FROM products;

-- Summary
SELECT category, COUNT(*) as total, SUM(stock) as total_stock
FROM products
GROUP BY category;
