-- ============================================
-- KisanMitra Database Schema
-- ============================================

CREATE DATABASE IF NOT EXISTS kisanmitra_db;
USE kisanmitra_db;

-- Farmers Table
CREATE TABLE IF NOT EXISTS farmers (
    farmer_id   INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    phone       VARCHAR(15)  NOT NULL UNIQUE,
    address     VARCHAR(255),
    password    VARCHAR(255) NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Customers Table
CREATE TABLE IF NOT EXISTS customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    phone       VARCHAR(15)  NOT NULL UNIQUE,
    address     VARCHAR(255),
    password    VARCHAR(255) NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Products Table
CREATE TABLE IF NOT EXISTS products (
    product_id   INT AUTO_INCREMENT PRIMARY KEY,
    farmer_id    INT NOT NULL,
    product_name VARCHAR(150) NOT NULL,
    price        DECIMAL(10,2) NOT NULL,
    quantity     INT NOT NULL DEFAULT 0,
    description  TEXT,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (farmer_id) REFERENCES farmers(farmer_id) ON DELETE CASCADE
);

-- Orders Table
CREATE TABLE IF NOT EXISTS orders (
    order_id    INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    product_id  INT NOT NULL,
    quantity    INT NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    status      ENUM('PLACED','CONFIRMED','DISPATCHED','DELIVERED','CANCELLED') DEFAULT 'PLACED',
    order_date  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    FOREIGN KEY (product_id)  REFERENCES products(product_id)
);

-- Sample seed data
INSERT INTO farmers (name, phone, address, password) VALUES
('Raju Sharma',   '9876543210', 'Village Sundarpur, Rajasthan', 'farmer123'),
('Meena Patel',   '9123456780', 'Anand District, Gujarat',      'meena456'),
('Vijay Kumar',   '9988776655', 'Ludhiana, Punjab',             'vijay789');

INSERT INTO customers (name, phone, address, password) VALUES
('Amit Gupta',   '8800112233', 'Sector 12, Delhi',     'amit123'),
('Priya Singh',  '7700998877', 'Koramangala, Bangalore', 'priya456');

INSERT INTO products (farmer_id, product_name, price, quantity, description) VALUES
(1, 'Wheat (1 kg)',        25.00, 500, 'Fresh Rajasthani wheat, pesticide-free'),
(1, 'Bajra (1 kg)',        30.00, 300, 'Organic bajra directly from farm'),
(2, 'Groundnut Oil (1 L)', 180.00, 100, 'Cold-pressed, pure groundnut oil'),
(2, 'Turmeric Powder (100g)', 45.00, 200, 'Pure turmeric ground fresh'),
(3, 'Basmati Rice (1 kg)', 90.00, 400, 'Premium aged basmati from Punjab');
