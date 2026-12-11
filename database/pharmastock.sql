-- PharmaStock database. Import once in phpMyAdmin (Import tab).
CREATE DATABASE IF NOT EXISTS pharmastock;
USE pharmastock;

CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash CHAR(64)     NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    -- SHA-256 of the one-time recovery code shown at sign-up (used by "Forgot password?")
    recovery_code_hash CHAR(64) NULL
);

CREATE TABLE suppliers (
    supplier_id    INT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(100) NOT NULL UNIQUE,
    contact_person VARCHAR(100) NOT NULL,
    phone          VARCHAR(30)  NOT NULL,
    address        VARCHAR(200) NOT NULL
);

CREATE TABLE products (
    product_id    INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100)  NOT NULL UNIQUE,
    category      VARCHAR(50)   NOT NULL,
    price         DECIMAL(10,2) NOT NULL,
    reorder_level INT           NOT NULL,
    active        TINYINT       NOT NULL DEFAULT 1
);

CREATE TABLE batches (
    batch_id     INT AUTO_INCREMENT PRIMARY KEY,
    product_id   INT         NOT NULL,
    supplier_id  INT         NOT NULL,
    batch_number VARCHAR(50) NOT NULL,
    quantity     INT         NOT NULL,
    expiry_date  DATE        NULL,
    UNIQUE (product_id, batch_number),
    FOREIGN KEY (product_id)  REFERENCES products(product_id),
    FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
);

CREATE TABLE sales (
    sale_id   INT AUTO_INCREMENT PRIMARY KEY,
    user_id   INT           NOT NULL,
    sale_date DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total     DECIMAL(10,2) NOT NULL,
    cash      DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE sale_items (
    sale_item_id INT AUTO_INCREMENT PRIMARY KEY,
    sale_id      INT           NOT NULL,
    batch_id     INT           NOT NULL,
    quantity     INT           NOT NULL,
    price        DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (sale_id)  REFERENCES sales(sale_id),
    FOREIGN KEY (batch_id) REFERENCES batches(batch_id)
);

-- Expired stock that was removed from the shelf
CREATE TABLE disposals (
    disposal_id INT AUTO_INCREMENT PRIMARY KEY,
    batch_id    INT           NOT NULL,
    quantity    INT           NOT NULL,
    loss        DECIMAL(10,2) NOT NULL,
    disposed_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (batch_id) REFERENCES batches(batch_id)
);

-- Default login: admin / admin123
-- (admin gets a recovery code the first time it logs in)
INSERT INTO users (username, password_hash, full_name)
VALUES ('admin', SHA2('admin123', 256), 'Administrator');

-- Sample data for testing only. Replace with real data.
INSERT INTO suppliers (name, contact_person, phone, address) VALUES
('Sample Supplier A', 'Contact A', '09000000001', 'Sample Address A'),
('Sample Supplier B', 'Contact B', '09000000002', 'Sample Address B');

INSERT INTO products (name, category, price, reorder_level) VALUES
('Paracetamol 500 mg', 'Pain reliever', 3.00, 50),
('Amoxicillin 500 mg', 'Antibiotic', 9.50, 40),
('Cetirizine 10 mg', 'Antihistamine', 6.00, 30),
('Ascorbic Acid 500 mg', 'Vitamins', 2.50, 100);

INSERT INTO batches (product_id, supplier_id, batch_number, quantity, expiry_date) VALUES
(1, 1, 'PCM-031', 18,  DATE_ADD(CURDATE(), INTERVAL 250 DAY)),
(2, 1, 'AMX-014', 24,  DATE_SUB(CURDATE(), INTERVAL 11 DAY)),
(2, 1, 'AMX-015', 120, DATE_ADD(CURDATE(), INTERVAL 400 DAY)),
(3, 2, 'CTZ-007', 40,  DATE_ADD(CURDATE(), INTERVAL 35 DAY)),
(3, 2, 'CTZ-008', 60,  DATE_ADD(CURDATE(), INTERVAL 500 DAY)),
(4, 2, 'ASC-002', 350, DATE_ADD(CURDATE(), INTERVAL 600 DAY));
