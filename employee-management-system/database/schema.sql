CREATE DATABASE IF NOT EXISTS employee_db;
USE employee_db;

CREATE TABLE IF NOT EXISTS employees (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    phone       VARCHAR(20),
    department  VARCHAR(50)  NOT NULL,
    designation VARCHAR(50),
    salary      DECIMAL(10,2) DEFAULT 0
);

INSERT INTO employees (name, email, phone, department, designation, salary) VALUES
('Ravi Kumar',  'ravi@example.com',  '9876543210', 'IT',      'Developer',  55000),
('Priya Sharma','priya@example.com', '9123456780', 'HR',      'HR Manager', 48000);
