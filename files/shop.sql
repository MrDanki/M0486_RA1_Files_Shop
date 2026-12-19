CREATE DATABASE IF NOT EXISTS shop;
USE shop;

DROP TABLE IF EXISTS historical_inventory;
DROP TABLE IF EXISTS inventory;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS employee;

-- Empleados (login)
CREATE TABLE employee(
    employeeId INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    password VARCHAR(100)
);

INSERT INTO employee (employeeId, name, password)
VALUES
(1,'Jeff','a'),
(2,'Maximov','b'),
(3,'Vladimir','c');

-- Inventario actual
CREATE TABLE inventory (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    wholesalerPrice DECIMAL(10,2) NOT NULL,
    available TINYINT(1) NOT NULL DEFAULT 1,
    stock INT NOT NULL DEFAULT 0
);

INSERT INTO inventory (id, name, wholesalerPrice, available, stock)
VALUES
(1,'Manzana',10.00,1,10),
(2,'Fresa',5.00,1,20);

-- Histórico de exportaciones del inventario
CREATE TABLE historical_inventory (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_product INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    wholesalerPrice DECIMAL(10,2) NOT NULL,
    available TINYINT(1) NOT NULL DEFAULT 1,
    stock INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

SELECT * FROM employee;
SELECT * FROM inventory;
SELECT * FROM historical_inventory;