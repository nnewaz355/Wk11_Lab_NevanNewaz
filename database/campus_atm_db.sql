CREATE DATABASE IF NOT EXISTS campus_atm_db;
USE campus_atm_db;

drop table IF EXISTS transactions;
drop table IF EXISTS accounts;

CREATE TABLE IF NOT EXISTS accounts (
account_id INT PRIMARY KEY AUTO_INCREMENT,
account_number VARCHAR(20) NOT NULL UNIQUE,
customer_name VARCHAR(100) NOT NULL,
pin_hash VARCHAR(255) NOT NULL,
balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS transactions (
transaction_id BIGINT PRIMARY KEY AUTO_INCREMENT,
account_id INT NOT NULL,
transaction_type VARCHAR(20) NOT NULL,
amount DECIMAL(12,2) NOT NULL,
balance_after DECIMAL(12,2) NOT NULL,
transaction_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
FOREIGN KEY (account_id) REFERENCES accounts(account_id)
);

INSERT INTO accounts (account_number, customer_name, pin_hash, balance) VALUES
('1000000001', 'John Smith', SHA2('1234', 256), 500.00),
('1000000002', 'Jane Doe', SHA2('5678', 256), 1000.00); 