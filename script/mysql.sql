CREATE DATABASE IF NOT EXISTS pixel_gamers
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE pixel_gamers;

-- Tabla de Clientes (Entidad relacionada - C4)
CREATE TABLE cliente (
                         rut VARCHAR(12) PRIMARY KEY,
                         nombre_completo VARCHAR(100) NOT NULL,
                         telefono CHAR(9) NOT NULL,
                         correo VARCHAR(100) NOT NULL
);

-- Tabla de Productos Pedido (Herencia en tabla única - C1)
CREATE TABLE producto_pedido (
                                 id VARCHAR(8) PRIMARY KEY,
                                 tipo ENUM('Videojuego', 'Consola', 'Periferico') NOT NULL,
                                 nombre VARCHAR(100) NOT NULL,
                                 precio_base INT NOT NULL CHECK (precio_base BETWEEN 5000 AND 1500000),
                                 plataforma ENUM('PlayStation', 'Xbox', 'Nintendo', 'PC') NOT NULL,
                                 estado ENUM('REGISTRADO', 'EN_PREPARACION', 'LISTO_PARA_ENTREGA', 'ENTREGADO') NOT NULL DEFAULT 'REGISTRADO',
                                 cliente_rut VARCHAR(12) NOT NULL,

    -- Datos propios de Videojuego
                                 formato ENUM('Físico', 'Digital') NULL,
                                 clasificacion_edad ENUM('E', 'T', 'M') NULL,

    -- Datos propios de Consola
                                 capacidad INT NULL CHECK (capacidad IS NULL OR capacidad BETWEEN 64 AND 4096),
                                 control_adicional BOOLEAN NULL,

    -- Datos propios de Periférico
                                 tipo_conexion ENUM('Cableado', 'Inalámbrico', 'Bluetooth') NULL,
                                 meses_garantia INT NULL CHECK (meses_garantia IS NULL OR meses_garantia BETWEEN 0 AND 24),

                                 CONSTRAINT fk_producto_cliente
                                     FOREIGN KEY (cliente_rut) REFERENCES cliente(rut)
                                         ON UPDATE CASCADE
                                         ON DELETE RESTRICT
);

-- Datos ficticios de prueba (opcional, para verificar la tabla principal)
INSERT INTO cliente (rut, nombre_completo, telefono, correo) VALUES
                                                                 ('12345678-5', 'Camila Rojas', '987654321', 'camila.rojas@correo.cl'),
                                                                 ('19876543-0', 'Diego Morales', '912345678', 'diego.morales@correo.cl');

INSERT INTO producto_pedido (
    id, tipo, nombre, precio_base, plataforma, estado, cliente_rut,
    formato, clasificacion_edad, capacidad, control_adicional, tipo_conexion, meses_garantia
) VALUES
      ('JUE-2045', 'Videojuego', 'The Legend of Zelda: Tears of the Kingdom', 59990, 'Nintendo', 'REGISTRADO', '12345678-5', 'Físico', 'E', NULL, NULL, NULL, NULL),
      ('CON-0118', 'Consola', 'PlayStation 5 Slim', 549990, 'PlayStation', 'EN_PREPARACION', '19876543-0', NULL, NULL, 1024, TRUE, NULL, NULL),
      ('PER-0301', 'Periferico', 'Audífonos Gamer Pro', 45000, 'PC', 'LISTO_PARA_ENTREGA', '12345678-5', NULL, NULL, NULL, NULL, 'Inalámbrico', 12);

