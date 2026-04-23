-- ==========================================
-- PostgreSQL Schema
-- ==========================================
-- 1. Crear la base de datos manualmente:
-- CREATE DATABASE appdb;
-- 2. Conectarse a la base de datos (en psql: \c appdb)

CREATE TABLE IF NOT EXISTS usuarios (
    id      SERIAL PRIMARY KEY,
    nombre  VARCHAR(100) NOT NULL,
    email   VARCHAR(150) NOT NULL UNIQUE
);

CREATE INDEX IF NOT EXISTS idx_nombre ON usuarios(nombre);


-- ==========================================
-- MySQL Schema (Referencia)
-- ==========================================
-- CREATE DATABASE IF NOT EXISTS appdb;
-- USE appdb;

-- CREATE TABLE IF NOT EXISTS usuarios (
--     id      INT AUTO_INCREMENT PRIMARY KEY,
--     nombre  VARCHAR(100) NOT NULL,
--     email   VARCHAR(150) NOT NULL UNIQUE,
--     INDEX idx_nombre (nombre)
-- );

-- CREATE TABLE IF NOT EXISTS producto (
--     id INT AUTO_INCREMENT PRIMARY KEY,
--     nombre VARCHAR(100) NOT NULL,
--     categoria VARCHAR(100) NOT NULL,
--     precio DECIMAL(10,2) NOT NULL,
--     stock INT NOT NULL DEFAULT 0
-- );

-- INSERT INTO producto (nombre, categoria, precio, stock) VALUES
-- ('Teclado', 'Perifericos', 120.50, 15),
-- ('Mouse', 'Perifericos', 80.00, 30),
-- ('Monitor', 'Pantallas', 950.99, 8);

CREATE TABLE IF NOT EXISTS producto (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    categoria VARCHAR(100) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    stock INTEGER NOT NULL DEFAULT 0
);

INSERT INTO producto (nombre, categoria, precio, stock) VALUES
('Teclado', 'Perifericos', 120.50, 15),
('Mouse', 'Perifericos', 80.00, 30),
('Monitor', 'Pantallas', 950.99, 8);
