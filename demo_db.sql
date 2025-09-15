-- --------------------------------------------------------
-- Host:                         127.0.0.1
-- Versión del servidor:         10.4.32-MariaDB - mariadb.org binary distribution
-- SO del servidor:              Win64
-- HeidiSQL Versión:             12.11.0.7065
-- --------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;


-- Volcando estructura de base de datos para demo_db
CREATE DATABASE IF NOT EXISTS `demo_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */;
USE `demo_db`;

-- Volcando estructura para tabla demo_db.clientes
CREATE TABLE IF NOT EXISTS `clientes` (
  `cliente_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `identificacion` varchar(50) NOT NULL,
  `contrasena` varchar(255) NOT NULL,
  `estado` varchar(20) NOT NULL,
  `fecha_creacion` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`cliente_id`),
  KEY `identificacion` (`identificacion`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Volcando datos para la tabla demo_db.clientes: ~2 rows (aproximadamente)
INSERT INTO `clientes` (`cliente_id`, `identificacion`, `contrasena`, `estado`, `fecha_creacion`) VALUES
	(1, '1723586945', 'ejemplo', 'Activo', '2025-09-15 17:57:48'),
	(2, '1789654125', 'segundo', 'Inactivo', '2025-09-15 18:11:12');

-- Volcando estructura para tabla demo_db.cuentas
CREATE TABLE IF NOT EXISTS `cuentas` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `numero_cuenta` varchar(20) NOT NULL,
  `tipo_cuenta` varchar(20) NOT NULL,
  `saldo_inicial` decimal(15,2) DEFAULT 0.00,
  `cliente_id` bigint(20) NOT NULL,
  `estado` varchar(20) NOT NULL DEFAULT 'Activa',
  `fecha_creacion` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `numero_cuenta` (`numero_cuenta`),
  KEY `cliente_id` (`cliente_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Volcando datos para la tabla demo_db.cuentas: ~2 rows (aproximadamente)
INSERT INTO `cuentas` (`id`, `numero_cuenta`, `tipo_cuenta`, `saldo_inicial`, `cliente_id`, `estado`, `fecha_creacion`) VALUES
	(1, '45896545245454', 'Ahorros', 600.00, 1, 'Activa', '2025-09-15 17:59:19'),
	(2, '899999999', 'Plazo Fijo', 900.00, 2, 'Activa', '2025-09-15 18:11:57');

-- Volcando estructura para tabla demo_db.movimientos
CREATE TABLE IF NOT EXISTS `movimientos` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `cuenta_id` bigint(20) NOT NULL,
  `tipo_movimiento` varchar(20) NOT NULL,
  `monto` decimal(15,2) NOT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `fecha_movimiento` timestamp NOT NULL DEFAULT current_timestamp(),
  `saldo_anterior` decimal(15,2) NOT NULL,
  `saldo_nuevo` decimal(15,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `cuenta_id` (`cuenta_id`),
  CONSTRAINT `movimientos_ibfk_1` FOREIGN KEY (`cuenta_id`) REFERENCES `cuentas` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Volcando datos para la tabla demo_db.movimientos: ~2 rows (aproximadamente)
INSERT INTO `movimientos` (`id`, `cuenta_id`, `tipo_movimiento`, `monto`, `descripcion`, `fecha_movimiento`, `saldo_anterior`, `saldo_nuevo`) VALUES
	(1, 1, 'DEPOSITO', 1000.00, 'ejemplo', '2025-09-15 18:01:45', 600.00, 1600.00),
	(4, 2, 'RETIRO', 400.00, 'retiro', '2025-09-15 18:12:46', 900.00, 500.00);

-- Volcando estructura para tabla demo_db.personas
CREATE TABLE IF NOT EXISTS `personas` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `genero` varchar(20) NOT NULL,
  `edad` int(11) NOT NULL,
  `identificacion` varchar(50) NOT NULL,
  `direccion` varchar(255) DEFAULT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  `fecha_creacion` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `identificacion` (`identificacion`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Volcando datos para la tabla demo_db.personas: ~2 rows (aproximadamente)
INSERT INTO `personas` (`id`, `nombre`, `genero`, `edad`, `identificacion`, `direccion`, `telefono`, `fecha_creacion`) VALUES
	(1, 'FELIPE', 'Masculino', 32, '1723586945', 'QUITO PICHINCHA', '2634434', '2025-09-15 02:53:35'),
	(2, 'Belen ', 'Femenino', 42, '1789654125', 'valle de los chillos', '0952364789', '2025-09-15 18:09:58');

-- Volcando estructura para tabla demo_db.usuarios
CREATE TABLE IF NOT EXISTS `usuarios` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `email` varchar(150) NOT NULL,
  `fecha_creacion` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Volcando datos para la tabla demo_db.usuarios: ~0 rows (aproximadamente)

-- Volcando estructura para procedimiento demo_db.SP_actualizar_cuentas
DELIMITER //
CREATE PROCEDURE `SP_actualizar_cuentas`(
    IN p_id BIGINT,
    IN p_numero_cuenta VARCHAR(50),
    IN p_tipo_cuenta VARCHAR(50),
    IN p_saldo_inicial DECIMAL(15,2),
    IN p_estado VARCHAR(20)
)
BEGIN
    UPDATE cuentas 
    SET 
        numero_cuenta = p_numero_cuenta,
        tipo_cuenta = p_tipo_cuenta,
        saldo_inicial = p_saldo_inicial,
        estado = p_estado
    WHERE id = p_id;
    
    SELECT 'Cuenta actualizada exitosamente' AS mensaje;
END//
DELIMITER ;

-- Volcando estructura para procedimiento demo_db.SP_actualizar_lista_clientes
DELIMITER //
CREATE PROCEDURE `SP_actualizar_lista_clientes`()
BEGIN
    -- Obtener todos los clientes ordenados por fecha de creación
    SELECT 
        cliente_id,
        identificacion,
        contrasena,
        estado,
        fecha_creacion
    FROM clientes 
    ORDER BY fecha_creacion ASC;
    
    -- Mensaje de éxito
    SELECT 'Lista de clientes actualizada exitosamente' AS mensaje;
    
END//
DELIMITER ;

-- Volcando estructura para procedimiento demo_db.SP_eliminar_clientes
DELIMITER //
CREATE PROCEDURE `SP_eliminar_clientes`(
    IN p_cliente_id BIGINT
)
BEGIN
    DELETE FROM clientes WHERE cliente_id = p_cliente_id;
    SELECT 'Cliente eliminado exitosamente' AS mensaje;
END//
DELIMITER ;

-- Volcando estructura para procedimiento demo_db.SP_eliminar_cuenta
DELIMITER //
CREATE PROCEDURE `SP_eliminar_cuenta`(
    IN p_id BIGINT
)
BEGIN
    DELETE FROM cuentas WHERE id = p_id;
    SELECT 'Cuenta eliminada exitosamente' AS mensaje;
END//
DELIMITER ;

-- Volcando estructura para procedimiento demo_db.Sp_guardar_cliente
DELIMITER //
CREATE PROCEDURE `Sp_guardar_cliente`(
    IN p_identificacion VARCHAR(50),
    IN p_contrasena VARCHAR(255),
    IN p_estado VARCHAR(20)
)
BEGIN
    INSERT INTO clientes (
        identificacion, 
        contrasena, 
        estado, 
        fecha_creacion
    )
    VALUES (
        p_identificacion, 
        p_contrasena, 
        COALESCE(p_estado, 'Activo'), 
        NOW()
    );
END//
DELIMITER ;

-- Volcando estructura para procedimiento demo_db.SP_guardar_cuenta
DELIMITER //
CREATE PROCEDURE `SP_guardar_cuenta`(
    IN p_numero_cuenta VARCHAR(50),
    IN p_tipo_cuenta VARCHAR(50),
    IN p_saldo_inicial DECIMAL(15,2),
    IN p_estado VARCHAR(20),
    IN p_cliente_id BIGINT
)
BEGIN
    INSERT INTO cuentas (numero_cuenta, tipo_cuenta, saldo_inicial, estado, cliente_id, fecha_creacion)
    VALUES (p_numero_cuenta, p_tipo_cuenta, p_saldo_inicial, p_estado, p_cliente_id, NOW());
    
    SELECT 'Cuenta guardada exitosamente' AS mensaje;
END//
DELIMITER ;

-- Volcando estructura para procedimiento demo_db.SP_Insert_Update_Personas
DELIMITER //
CREATE PROCEDURE `SP_Insert_Update_Personas`(
    IN p_id BIGINT,
    IN p_nombre VARCHAR(100),
    IN p_genero VARCHAR(20),
    IN p_edad INT,
    IN p_identificacion VARCHAR(50),
    IN p_direccion VARCHAR(255),
    IN p_telefono VARCHAR(20),
    OUT p_resultado_id BIGINT,
    OUT p_operacion VARCHAR(20)
)
BEGIN
    -- Si p_id es NULL, es una inserción
    IF p_id IS NULL THEN
        INSERT INTO personas (nombre, genero, edad, identificacion, direccion, telefono, fecha_creacion)
        VALUES (p_nombre, p_genero, p_edad, p_identificacion, p_direccion, p_telefono, NOW());
        
        SET p_resultado_id = LAST_INSERT_ID();
        SET p_operacion = 'INSERT';
    ELSE
        -- Actualizar persona existente
        UPDATE personas 
        SET nombre = p_nombre,
            genero = p_genero,
            edad = p_edad,
            identificacion = p_identificacion,
            direccion = p_direccion,
            telefono = p_telefono
        WHERE id = p_id;
        
        SET p_resultado_id = p_id;
        SET p_operacion = 'UPDATE';
    END IF;
END//
DELIMITER ;

/*!40103 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;
