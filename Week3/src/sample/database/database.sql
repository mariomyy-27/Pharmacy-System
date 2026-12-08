
-- =====================================================
-- PHARMACY SYSTEM DATABASE
-- =====================================================

CREATE DATABASE IF NOT EXISTS pharmacy_db;

USE pharmacy_db;


-- =====================================================
-- MEDICINES TABLE
-- =====================================================

CREATE TABLE IF NOT EXISTS Medicines (

                                         id INT AUTO_INCREMENT PRIMARY KEY,

                                         name VARCHAR(100) NOT NULL UNIQUE,

    price DECIMAL(10,2) NOT NULL,

    quantity INT NOT NULL

    ) ENGINE=InnoDB;


-- =====================================================
-- USERS TABLE
-- =====================================================

CREATE TABLE IF NOT EXISTS Users (

                                     id INT AUTO_INCREMENT PRIMARY KEY,

                                     username VARCHAR(100) NOT NULL UNIQUE,

    password_hash VARCHAR(255) NOT NULL

    ) ENGINE=InnoDB;


-- =====================================================
-- SALES TABLE
-- =====================================================

CREATE TABLE IF NOT EXISTS Sales (

                                     id INT AUTO_INCREMENT PRIMARY KEY,

                                     medicine_id INT NOT NULL,

                                     price DECIMAL(10,2) NOT NULL,

    amount_sold INT NOT NULL,

    sale_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_sales_medicine

    FOREIGN KEY (medicine_id)

    REFERENCES Medicines(id)

    ) ENGINE=InnoDB;


-- =====================================================
-- SAMPLE MEDICINES
-- =====================================================

INSERT IGNORE INTO Medicines (name, price, quantity)
VALUES

('Panadol', 25.00, 100),

('Brufen', 35.00, 80),

('Augmentin', 75.00, 50),

('Cataflam', 30.00, 60),

('Vitamin C', 20.00, 120),

('Concor', 45.00, 40),

('Omeprazole', 28.00, 90),

('Zyrtec', 32.00, 70);


-- =====================================================
-- END OF DATABASE SETUP
-- =====================================================
