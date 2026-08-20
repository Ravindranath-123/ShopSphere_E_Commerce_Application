-- 1. AUTH DATABASE
CREATE DATABASE IF NOT EXISTS auth_db;
USE auth_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) DEFAULT 'CUSTOMER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO users (id, name, email, password_hash, role) VALUES 
(1, 'John Doe', 'john@example.com', 'password123', 'CUSTOMER'),
(2, 'Admin User', 'admin@shopsphere.com', 'admin123', 'ADMIN')
ON DUPLICATE KEY UPDATE id=id;

-- 2. CATALOG DATABASE
CREATE DATABASE IF NOT EXISTS catalog_db;
USE catalog_db;

CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    category_id BIGINT,
    price DECIMAL(10,2) NOT NULL,
    stock INT DEFAULT 0,
    description TEXT,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

INSERT INTO categories (id, name) VALUES 
(1, 'Electronics'), 
(2, 'Footwear')
ON DUPLICATE KEY UPDATE id=id;

INSERT INTO products (id, name, category_id, price, stock, description) VALUES 
(1, 'Wireless Headphones', 1, 99.99, 50, 'High-quality noise-canceling headphones'),
(2, 'Running Shoes', 2, 79.99, 100, 'Comfortable lightweight running shoes')
ON DUPLICATE KEY UPDATE id=id;

-- 3. ORDER DATABASE
CREATE DATABASE IF NOT EXISTS order_db;
USE order_db;

CREATE TABLE IF NOT EXISTS carts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS cart_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cart_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING'
);

INSERT INTO carts (id, user_id) VALUES (1, 1) ON DUPLICATE KEY UPDATE id=id;
INSERT INTO cart_items (id, cart_id, product_id, quantity) VALUES (1, 1, 1, 2) ON DUPLICATE KEY UPDATE id=id;
INSERT INTO orders (id, user_id, total_price, status) VALUES (1001, 1, 179.98, 'CONFIRMED') ON DUPLICATE KEY UPDATE id=id;

-- 4. ADMIN DATABASE
CREATE DATABASE IF NOT EXISTS admin_db;
USE admin_db;

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    action VARCHAR(255) NOT NULL,
    performed_by VARCHAR(100) NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO audit_logs (id, action, performed_by) VALUES (1, 'UPDATE_ORDER_STATUS', 'admin@shopsphere.com') ON DUPLICATE KEY UPDATE id=id;
