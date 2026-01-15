-- EcoRide Car Rental System - Database Schema
-- MySQL Database Structure

-- Create database
CREATE DATABASE IF NOT EXISTS ecoride_db;
USE ecoride_db;

-- Table: customers
CREATE TABLE IF NOT EXISTS customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nic_passport VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_nic (nic_passport),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Table: categories
CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert default categories
INSERT INTO categories (name, description) VALUES
('Compact Petrol Car', 'Small, fuel-efficient vehicles perfect for city driving'),
('Hybrid', 'Eco-friendly hybrid vehicles combining petrol and electric power'),
('Electric', 'Zero-emission fully electric vehicles'),
('Luxury SUV', 'Premium SUVs with advanced features and superior comfort')
ON DUPLICATE KEY UPDATE name=name;

-- Table: models
CREATE TABLE IF NOT EXISTS models (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE,
    INDEX idx_category (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert sample models
INSERT INTO models (name, category_id) VALUES
('Honda Civic', 1),
('Toyota Corolla', 1),
('Toyota Prius', 2),
('Honda Insight', 2),
('Tesla Model 3', 3),
('Nissan Leaf', 3),
('Range Rover Sport', 4),
('BMW X5', 4)
ON DUPLICATE KEY UPDATE name=name;

-- Table: cars
CREATE TABLE IF NOT EXISTS cars (
    id INT AUTO_INCREMENT PRIMARY KEY,
    model VARCHAR(100) NOT NULL,
    category VARCHAR(100) NOT NULL,
    daily_price DECIMAL(10, 2) NOT NULL,
    free_km INT NOT NULL DEFAULT 100,
    extra_km_charge DECIMAL(10, 2) NOT NULL,
    tax_rate DECIMAL(5, 2) NOT NULL DEFAULT 10.00,
    status VARCHAR(20) NOT NULL DEFAULT 'Available',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_status (status),
    CHECK (daily_price >= 0),
    CHECK (free_km >= 0),
    CHECK (extra_km_charge >= 0),
    CHECK (status IN ('Available', 'Reserved', 'Maintenance'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert sample cars
INSERT INTO cars (model, category, daily_price, free_km, extra_km_charge, tax_rate, status) VALUES
('Honda Civic', 'Compact Petrol Car', 5000.00, 100, 50.00, 10.0, 'Available'),
('Toyota Corolla', 'Compact Petrol Car', 5200.00, 100, 50.00, 10.0, 'Available'),
('Toyota Prius', 'Hybrid', 7500.00, 150, 60.00, 12.0, 'Available'),
('Honda Insight', 'Hybrid', 7300.00, 150, 60.00, 12.0, 'Available'),
('Tesla Model 3', 'Electric', 12000.00, 200, 80.00, 15.0, 'Available'),
('Nissan Leaf', 'Electric', 10500.00, 180, 75.00, 15.0, 'Available'),
('Range Rover Sport', 'Luxury SUV', 18000.00, 120, 100.00, 18.0, 'Available'),
('BMW X5', 'Luxury SUV', 20000.00, 120, 110.00, 18.0, 'Available')
ON DUPLICATE KEY UPDATE model=model;

-- Table: reservations
CREATE TABLE IF NOT EXISTS reservations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    booking_id VARCHAR(50) NOT NULL UNIQUE,
    customer_id INT NOT NULL,
    car_id INT,
    category VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    days INT NOT NULL,
    total_km INT NOT NULL,
    deposit DECIMAL(10, 2) NOT NULL DEFAULT 5000.00,
    status VARCHAR(20) NOT NULL DEFAULT 'Confirmed',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
    FOREIGN KEY (car_id) REFERENCES cars(id) ON DELETE SET NULL,
    INDEX idx_customer (customer_id),
    INDEX idx_car (car_id),
    INDEX idx_booking (booking_id),
    INDEX idx_dates (start_date, end_date),
    INDEX idx_status (status),
    CHECK (days > 0),
    CHECK (total_km >= 0),
    CHECK (status IN ('Confirmed', 'Completed', 'Cancelled'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Table: invoices
CREATE TABLE IF NOT EXISTS invoices (
    id INT AUTO_INCREMENT PRIMARY KEY,
    reservation_id INT NOT NULL,
    customer_id INT NOT NULL,
    car_id INT NOT NULL,
    base_price DECIMAL(10, 2) NOT NULL,
    discount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    extra_km_charge DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    tax DECIMAL(10, 2) NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (reservation_id) REFERENCES reservations(id) ON DELETE CASCADE,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
    FOREIGN KEY (car_id) REFERENCES cars(id) ON DELETE CASCADE,
    INDEX idx_reservation (reservation_id),
    INDEX idx_customer (customer_id),
    CHECK (base_price >= 0),
    CHECK (discount >= 0),
    CHECK (extra_km_charge >= 0),
    CHECK (tax >= 0),
    CHECK (total_amount >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Sample customer for testing
INSERT INTO customers (nic_passport, name, phone, email) VALUES
('199512345678', 'John Doe', '+94771234567', 'john.doe@example.com'),
('198876543210', 'Jane Smith', '+94777654321', 'jane.smith@example.com'),
('200012345678', 'Bob Wilson', '+94712345678', 'bob.wilson@example.com')
ON DUPLICATE KEY UPDATE name=name;

-- Display table information
SELECT 'Database created successfully!' AS Status;
SELECT 'Tables created:' AS Info;
SHOW TABLES;
