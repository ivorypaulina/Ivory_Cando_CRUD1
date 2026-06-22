-- 1. Creación de la BD
CREATE DATABASE IF NOT EXISTS clinica_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- 2. Selección de BD
USE clinica_db;

-- 3. Tabla
CREATE TABLE IF NOT EXISTS pacientes (
    cedula       VARCHAR(10)  PRIMARY KEY,
    nombres      VARCHAR(100) NOT NULL,
    apellidos    VARCHAR(100) NOT NULL,
    fecha_nac    DATE         NOT NULL,
    genero       VARCHAR(10)  NOT NULL,
    telefono     VARCHAR(10)  NOT NULL,
    email        VARCHAR(150),
    tipo_sangre  VARCHAR(5)   NOT NULL,
    alergias     TEXT,
    activo       BOOLEAN      DEFAULT TRUE
);

-- ============================================================
-- Datos de prueba (opcionales)
-- ============================================================
INSERT INTO pacientes VALUES
('0912345671','Kelly','Benavides','2001-05-15','Femenino','0991234567','kelly@gmail.com','O+','Ninguna',TRUE),
('0987654322','María','Tonato','1985-11-22','Femenino','0212345678','maria@gmail.com','A+','Penicilina',TRUE),
('1122334456','Carlos','Ramírez','2000-03-08','Masculino','0998765432','carlos@gmail.com','B-','Ibuprofeno',TRUE),
('1472583691','Roberto','Cedenio','2000-03-08','Masculino','0998765432','gabo@gmail.com','A-','Paracetamol',TRUE);
