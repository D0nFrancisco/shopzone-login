-- ============================================================
-- ShopZone — Script SQL para el módulo de Login
-- Base de datos: shopzone_db
-- Compatible con MySQL 8.0
-- ============================================================

CREATE DATABASE IF NOT EXISTS shopzone_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE shopzone_db;

-- ============================================================
-- Tabla USUARIOS
-- Almacena clientes y administradores.
-- Las contraseñas se guardan hasheadas con BCrypt (Spring Security).
-- ============================================================
CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario      BIGINT          NOT NULL AUTO_INCREMENT,
    nombre          VARCHAR(80)     NOT NULL,
    apellido        VARCHAR(80)     NOT NULL,
    correo          VARCHAR(120)    NOT NULL UNIQUE,
    contrasena      VARCHAR(255)    NOT NULL,   -- hash BCrypt (~60 chars)
    telefono        VARCHAR(20),
    direccion       TEXT,
    rol             VARCHAR(10)     NOT NULL DEFAULT 'cliente',  -- 'cliente' o 'admin'
    activo          TINYINT(1)      NOT NULL DEFAULT 1,
    fecha_registro  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_usuario),
    CONSTRAINT chk_rol CHECK (rol IN ('cliente', 'admin'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- DATOS DE PRUEBA
-- Contraseñas hasheadas con BCrypt (factor 12):
--   admin123  → $2a$12$...
--   cliente123 → $2a$12$...
--
-- Para generar hashes propios: https://bcrypt-generator.com
-- O usar Spring Security:
--   new BCryptPasswordEncoder(12).encode("admin123")
-- ============================================================

-- Administrador de prueba
-- Contraseña en texto plano: admin123
INSERT INTO usuarios (nombre, apellido, correo, contrasena, telefono, rol, activo)
VALUES (
    'Carlos',
    'Administrador',
    'admin@shopzone.com',
    '$2a$12$eN8s7yOuTgKoqRl2VHxrJu0t8gO8XsRXNfBk5OaQ4V8YFzLwFv1hy',
    '3001234567',
    'admin',
    1
);

-- Cliente de prueba
-- Contraseña en texto plano: cliente123
INSERT INTO usuarios (nombre, apellido, correo, contrasena, telefono, direccion, rol, activo)
VALUES (
    'Frank',
    'Gualdron',
    'frank@email.com',
    '$2a$12$V6v8vZlFGfHN1JRSk5hXpO2wqMNlEwYBzVuHQRh0fWRxQnO1MXKWG',
    '3107654321',
    'Bucaramanga, Santander',
    'cliente',
    1
);

INSERT INTO usuarios (nombre, apellido, correo, contrasena, telefono, direccion, rol, activo)
VALUES (
    'Julian',
    'Florez',
    'julian@email.com',
    '$2a$12$V6v8vZlFGfHN1JRSk5hXpO2wqMNlEwYBzVuHQRh0fWRxQnO1MXKWG',
    '3119876543',
    'Bucaramanga, Santander',
    'cliente',
    1
);

-- ============================================================
-- Verificar inserción
-- ============================================================
SELECT id_usuario, nombre, apellido, correo, rol, activo, fecha_registro
FROM usuarios;
