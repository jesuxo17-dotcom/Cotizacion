-- Punto 10: crear la tabla cotizacion en MySQL
-- Ejecutar en MySQL Workbench (rayo amarillo "Execute")

CREATE DATABASE IF NOT EXISTS sistemas;
USE sistemas;

CREATE TABLE IF NOT EXISTS cotizacion (
    idCotizacion  INT          NOT NULL AUTO_INCREMENT,
    numCotizacion VARCHAR(15)  NOT NULL,
    descripcion   VARCHAR(50)  NOT NULL,
    precio        FLOAT        NOT NULL,
    porcentaje    FLOAT        NOT NULL,
    plazos        INT          NOT NULL,
    fecha         DATE         NULL DEFAULT NULL,
    status        INT          NULL DEFAULT NULL,
    PRIMARY KEY (idCotizacion)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- status: 0 = habilitada (activa), 1 = deshabilitada

-- Registro de prueba (opcional)
-- INSERT INTO cotizacion (numCotizacion, descripcion, precio, porcentaje, plazos, fecha, status)
-- VALUES ('C001', 'Laptop', 12000, 20, 12, CURDATE(), 0);
