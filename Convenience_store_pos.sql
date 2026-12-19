CREATE DATABASE IF NOT EXISTS convenience_pos;
USE convenience_pos;

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    stock_quantity INT NOT NULL
);

CREATE TABLE IF NOT EXISTS sales (
    sale_id INT AUTO_INCREMENT PRIMARY KEY,
    sale_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10,2) NOT NULL,
    cashier_name VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS sale_items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    sale_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (sale_id) REFERENCES sales(sale_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    sale_id INT NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    amount_paid DECIMAL(10,2) NOT NULL,
    change_amount DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (sale_id) REFERENCES sales(sale_id) ON DELETE CASCADE
);

INSERT INTO users (username, password, full_name, role) VALUES
('admin', 'admin123', 'Jerico B. Salac', 'Cashier'),
('Naranjo', 'Naranjo123', 'Harlan Naranjo', 'Cashier'),
('Bari', 'Bari123', 'Paul James Bari', 'Cashier'),
('Boniao', 'Boniao123', 'Mark John Boniao', 'Cashier'),
('Camilo', 'Camilo23', 'Jedrel Camilo', 'Cashier');

INSERT INTO products (product_name, category, price, stock_quantity) VALUES
('Coke 1.5L', 'Drinks', 65.00, 50),
('Sprite 500ml', 'Drinks', 35.00, 40),
('Mineral Water 500ml', 'Drinks', 20.00, 60),
('Chippy', 'Snacks', 15.00, 100),
('Piattos Cheese', 'Snacks', 28.00, 80),
('Kopiko Brown Coffee', 'Drinks', 12.00, 120),
('Pancit Canton Calamansi', 'Noodles', 18.00, 90),
('Lucky Me Beef', 'Noodles', 16.00, 70),
('Bioderm Soap', 'Essentials', 45.00, 30),
('Colgate Toothpaste', 'Essentials', 75.00, 25);

INSERT INTO sales (sale_id, sale_date, total_amount, cashier_name) VALUES
(1, '2026-12-10 10:15:00', 130.00, 'Jerico B. Salac'),
(2, '2026-12-10 11:30:00', 68.00, 'Paul Jame Bari');

INSERT INTO sale_items (sale_id, product_id, quantity, subtotal) VALUES
(1, 1, 2, 130.00),
(2, 4, 2, 30.00),
(2, 5, 1, 28.00),
(2, 6, 1, 10.00);

INSERT INTO payments (sale_id, payment_method, amount_paid, change_amount) VALUES
(1, 'Cash', 150.00, 20.00),
(2, 'Cash', 100.00, 32.00);