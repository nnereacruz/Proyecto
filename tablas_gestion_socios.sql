CREATE DATABASE DonacionesONG;
USE DonacionesONG;

-- Tabla de la ONG
CREATE TABLE ONG (
    id_ong INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    nif VARCHAR(15) NOT NULL UNIQUE,
    domicilio VARCHAR(200),
    beneficiaria_mecenazgo BOOLEAN NOT NULL DEFAULT TRUE
);

-- Tabla de los donantes
CREATE TABLE Donante (
    id_donante INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellidos VARCHAR(150),
    nif VARCHAR(15) NOT NULL UNIQUE,
    persona_juridica BOOLEAN DEFAULT FALSE
);

-- Tabla de donaciones
CREATE TABLE Donacion (
    id_donacion INT AUTO_INCREMENT PRIMARY KEY,
    id_donante INT NOT NULL,
    id_ong INT NOT NULL,
    fecha DATE NOT NULL,
    importe DECIMAL(12,2) NOT NULL,
    tipo ENUM('DINERO','ESPECIE') NOT NULL,
    valoracion_especie DECIMAL(12,2),
    actividad_prioritaria BOOLEAN DEFAULT FALSE,
    deduccion_autonomica BOOLEAN DEFAULT FALSE,
    revocada BOOLEAN DEFAULT FALSE,
    irrevocable BOOLEAN DEFAULT TRUE,
    destino VARCHAR(250),
    certificado_emitido BOOLEAN DEFAULT FALSE,
    ejercicio_fiscal YEAR NOT NULL,

    FOREIGN KEY (id_donante)
        REFERENCES Donante(id_donante),

    FOREIGN KEY (id_ong)
        REFERENCES ONG(id_ong),

    CHECK (importe >= 0)
);
