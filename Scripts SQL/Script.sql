CREATE DATABASE IF NOT EXISTS taller_db;
USE taller_db;

CREATE TABLE Vehiculo (
    id INT AUTO_INCREMENT PRIMARY KEY,     -- El número de orden 
    marca VARCHAR(100) NOT NULL,           -- Texto para la marca 
    modelo VARCHAR(100) NOT NULL,          -- Texto para el modelo 
    matricula VARCHAR(20) NOT NULL UNIQUE, -- La matrícula no se puede repetir 
    consumoHomologado DOUBLE               -- Número con decimales 
);