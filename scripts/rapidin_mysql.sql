
//Script de Base de Datos: Sistema Encomiendas Rapidin


CREATE DATABASE IF NOT EXISTS rapidin
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE rapidin;

DROP TABLE IF EXISTS envios;
DROP TABLE IF EXISTS clientes;

CREATE TABLE clientes (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(15) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(25) NOT NULL
);

CREATE TABLE envios (
    codigo VARCHAR(10) PRIMARY KEY,
    tipo_envio VARCHAR(20) NOT NULL,
    id_cliente INT NOT NULL,
    ciudad_destino VARCHAR(80) NOT NULL,
    costo_base DOUBLE NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'REGISTRADO',

    --Atributos propios de EnvioNormal
    peso_kg DOUBLE NULL,
    dias_estimados INT NULL,

    --Atributos propios de EnvioExpress
    requiere_firma BOOLEAN NULL,
    recargo_urgencia DOUBLE NULL,
    CONSTRAINT fk_envios_cliente
    FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
);

-- Datos iniciales de prueba

INSERT INTO clientes (rut, nombre, telefono)
VALUES('12345678-9', 'Camila Soto', '+56 9 8765 4321'),
      ('98765432-1', 'Matías Rojas', '+56 9 1234 5678');

INSERT INTO envios (
    codigo, tipo_envio, id_cliente, ciudad_destino, costo_base, estado,
    peso_kg, dias_estimados, requiere_firma, recargo_urgencia)
VALUES('ENV-1001', 'NORMAL', 1, 'Valparaíso', 4000, 'REGISTRADO', 3.5, 4, NULL, NULL),
      ('ENV-1002', 'EXPRESS', 2, 'Concepción', 6500, 'EN_TRANSITO', NULL, NULL, TRUE, 5000);