-- Autor: Martín Jaña

-- Creo la base de datos si no existe
CREATE DATABASE IF NOT EXISTS techfix_db;
USE techfix_db;

-- Tabla para guardar los datos de los clientes
CREATE TABLE cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(12) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    correo VARCHAR(100)
);

-- Tabla para los equipos que trae cada cliente
CREATE TABLE dispositivo (
    id_dispositivo INT AUTO_INCREMENT PRIMARY KEY,
    tipo VARCHAR(50) NOT NULL,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(80) NOT NULL,
    numero_serie VARCHAR(80),
    id_cliente INT NOT NULL,
    FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente)
);

-- Tabla para las órdenes de reparación
CREATE TABLE orden_servicio (

    id_orden INT AUTO_INCREMENT PRIMARY KEY,
    fecha_ingreso DATETIME DEFAULT CURRENT_TIMESTAMP,
    problema_reportado VARCHAR(255) NOT NULL,
    diagnostico VARCHAR(255),
    estado VARCHAR(30) DEFAULT 'INGRESADO',
    costo_estimado INT DEFAULT 0,
    id_dispositivo INT NOT NULL,
    FOREIGN KEY (id_dispositivo) REFERENCES dispositivo(id_dispositivo)
);

-- Inserto datos de prueba en cliente
INSERT INTO cliente (rut, nombre, telefono, correo) VALUES
    ('19.456.789-2', 'Camila Soto', '+56987654321', 'camila.soto@mail.cl'),
    ('18.123.456-K', 'Matías Rojas', '+56912345678', 'matias.rojas@mail.cl'),
    ('20.334.556-8', 'Valentina Muñoz', '+56955443322', 'vale.munoz@mail.cl');

-- Inserto datos de prueba en dispositivo
INSERT INTO dispositivo (tipo, marca, modelo, numero_serie, id_cliente) VALUES
    ('Notebook', 'Lenovo', 'IdeaPad 3', 'SN-LEN-9981', 1),
    ('Consola', 'Sony', 'PlayStation 5', 'SN-PS5-4420', 2),
    ('Smartphone', 'Samsung', 'Galaxy S23', 'SN-SAM-7712', 3);

-- Inserto datos de prueba en orden_servicio
INSERT INTO orden_servicio (problema_reportado, diagnostico, estado, costo_estimado, id_dispositivo) VALUES
    ('No enciende tras corte de luz', 'Falla en placa madre', 'EN_DIAGNOSTICO', 45000, 1),
    ('Se calienta mucho y suena el ventilador', 'Limpieza interna y pasta térmica', 'EN_REPARACION', 35000, 2),
    ('Pantalla quebrada y no funciona el táctil', 'Cambio de pantalla completo', 'INGRESADO', 85000, 3);