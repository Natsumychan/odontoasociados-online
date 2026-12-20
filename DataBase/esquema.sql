-- MySQL Workbench Forward Engineering

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema odontoasociados
-- -----------------------------------------------------

-- -----------------------------------------------------
-- Schema odontoasociados
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `odontoasociados` DEFAULT CHARACTER SET utf8mb3 ;
USE `odontoasociados` ;

-- -----------------------------------------------------
-- Table `odontoasociados`.`usuarios`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`usuarios` (
  `id_usuario` INT NOT NULL AUTO_INCREMENT,
  `nombre_usuario` VARCHAR(100) NOT NULL,
  `clave` VARCHAR(255) NOT NULL,
  `rol` ENUM('paciente', 'odontologo', 'recepcionista', 'administrador') NOT NULL,
  `nombres` VARCHAR(100) NOT NULL,
  `apellidos` VARCHAR(100) NOT NULL,
  `documento` VARCHAR(30) NOT NULL,
  `correo` VARCHAR(150) NOT NULL,
  `telefono` VARCHAR(20) NOT NULL,
  `fecha_registro` DATETIME(6) NOT NULL,
  `estado` BIT(1) NOT NULL,
  PRIMARY KEY (`id_usuario`),
  UNIQUE INDEX `unique_documento` (`documento` ASC) VISIBLE,
  UNIQUE INDEX `uk_usuarios_documento` (`documento` ASC) VISIBLE)
ENGINE = InnoDB
AUTO_INCREMENT = 11
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`administradores`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`administradores` (
  `id_usuario` INT NOT NULL,
  `area_cargo` VARCHAR(255) NULL DEFAULT NULL,
  `nivel_acceso` INT NULL DEFAULT NULL,
  PRIMARY KEY (`id_usuario`),
  CONSTRAINT `fk_administradores`
    FOREIGN KEY (`id_usuario`)
    REFERENCES `odontoasociados`.`usuarios` (`id_usuario`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`citas`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`citas` (
  `id_cita` INT NOT NULL AUTO_INCREMENT,
  `id_usuario_paciente` INT NOT NULL,
  `id_usuario_odontologo` INT NOT NULL,
  `fecha` DATE NOT NULL,
  `estado` VARCHAR(20) NOT NULL,
  `hora` TIME NOT NULL,
  `motivo` TEXT NULL DEFAULT NULL,
  `id_usuario_registro` INT NULL DEFAULT NULL,
  PRIMARY KEY (`id_cita`),
  INDEX `id_usuario_odontologo_idx` (`id_usuario_odontologo` ASC) VISIBLE,
  INDEX `id_usuario_paciente_idx` (`id_usuario_paciente` ASC) VISIBLE,
  INDEX `fk_citas_usuario_registro` (`id_usuario_registro` ASC) VISIBLE,
  CONSTRAINT `fk_citas_usuario_registro`
    FOREIGN KEY (`id_usuario_registro`)
    REFERENCES `odontoasociados`.`usuarios` (`id_usuario`),
  CONSTRAINT `fk_id_usuario_odontologo`
    FOREIGN KEY (`id_usuario_odontologo`)
    REFERENCES `odontoasociados`.`usuarios` (`id_usuario`)
    ON DELETE CASCADE,
  CONSTRAINT `fk_id_usuario_paciente`
    FOREIGN KEY (`id_usuario_paciente`)
    REFERENCES `odontoasociados`.`usuarios` (`id_usuario`))
ENGINE = InnoDB
AUTO_INCREMENT = 25
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`tratamientos`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`tratamientos` (
  `id_tratamiento` INT NOT NULL AUTO_INCREMENT,
  `nombre` VARCHAR(100) NOT NULL,
  `descripcion` TEXT NULL DEFAULT NULL,
  `costo` DOUBLE NOT NULL,
  `duracion_minutos` INT NOT NULL DEFAULT '30',
  PRIMARY KEY (`id_tratamiento`))
ENGINE = InnoDB
AUTO_INCREMENT = 7
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`citas_tratamientos`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`citas_tratamientos` (
  `id_cita` INT NOT NULL,
  `id_tratamiento` INT NOT NULL,
  PRIMARY KEY (`id_cita`, `id_tratamiento`),
  INDEX `fk_citas_tratamientos_tratamiento_idx` (`id_tratamiento` ASC) VISIBLE,
  CONSTRAINT ` fk_citas_tratamientos_cita`
    FOREIGN KEY (`id_cita`)
    REFERENCES `odontoasociados`.`citas` (`id_cita`),
  CONSTRAINT `fk_citas_tratamientos_tratamiento`
    FOREIGN KEY (`id_tratamiento`)
    REFERENCES `odontoasociados`.`tratamientos` (`id_tratamiento`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`metodos_pago`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`metodos_pago` (
  `id_metodo_pago` INT NOT NULL AUTO_INCREMENT,
  `nombre_metodo` VARCHAR(45) NOT NULL,
  PRIMARY KEY (`id_metodo_pago`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`facturas`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`facturas` (
  `id_factura` INT NOT NULL AUTO_INCREMENT,
  `id_cita` INT NOT NULL,
  `fecha_emision` DATE NOT NULL,
  `total` DECIMAL(10,2) NOT NULL,
  `id_metodo_pago` INT NOT NULL,
  PRIMARY KEY (`id_factura`),
  INDEX `id_cita_idx` (`id_cita` ASC) VISIBLE,
  INDEX `fk_facturas_metodospago_idx` (`id_metodo_pago` ASC) VISIBLE,
  CONSTRAINT `fk_facturas_metodospago`
    FOREIGN KEY (`id_metodo_pago`)
    REFERENCES `odontoasociados`.`metodos_pago` (`id_metodo_pago`),
  CONSTRAINT `fk_id_cita_factura`
    FOREIGN KEY (`id_cita`)
    REFERENCES `odontoasociados`.`citas` (`id_cita`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`facturas_tratamientos`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`facturas_tratamientos` (
  `id_factura` INT NOT NULL,
  `id_tratamiento` INT NOT NULL,
  `cantidad` INT NOT NULL,
  `subtotal` DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (`id_factura`, `id_tratamiento`),
  INDEX `id_tratamiento_idx` (`id_tratamiento` ASC) VISIBLE,
  CONSTRAINT `fk_id_factura_facturatratamiento`
    FOREIGN KEY (`id_factura`)
    REFERENCES `odontoasociados`.`facturas` (`id_factura`),
  CONSTRAINT `fk_id_tratamiento_facturatratamiento`
    FOREIGN KEY (`id_tratamiento`)
    REFERENCES `odontoasociados`.`tratamientos` (`id_tratamiento`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`pacientes`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`pacientes` (
  `id_usuario` INT NOT NULL,
  `grupo_sanguineo` VARCHAR(255) NULL DEFAULT NULL,
  `alergias` TEXT NULL DEFAULT NULL,
  `medicamento_alergia` TEXT NULL DEFAULT NULL,
  `eps` VARCHAR(255) NULL DEFAULT NULL,
  PRIMARY KEY (`id_usuario`),
  CONSTRAINT `fk_pacientes_usuarios`
    FOREIGN KEY (`id_usuario`)
    REFERENCES `odontoasociados`.`usuarios` (`id_usuario`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`historia_clinica`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`historia_clinica` (
  `id_historia_clinica` INT NOT NULL AUTO_INCREMENT,
  `id_usuario_paciente` INT NOT NULL,
  `fecha_creacion` DATETIME(6) NOT NULL,
  `fecha_actualizacion` DATETIME(6) NULL DEFAULT NULL,
  `observaciones_generales` TEXT NULL DEFAULT NULL,
  PRIMARY KEY (`id_historia_clinica`),
  UNIQUE INDEX `uk_historia_clinica_paciente` (`id_usuario_paciente` ASC) VISIBLE,
  CONSTRAINT `fk_historia_clinica_paciente`
    FOREIGN KEY (`id_usuario_paciente`)
    REFERENCES `odontoasociados`.`pacientes` (`id_usuario`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`odontologos`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`odontologos` (
  `id_usuario` INT NOT NULL,
  `especialidad` VARCHAR(255) NULL DEFAULT NULL,
  `numero_licencia` VARCHAR(255) NULL DEFAULT NULL,
  `trayectoria_profesional` INT NULL DEFAULT NULL,
  PRIMARY KEY (`id_usuario`),
  CONSTRAINT `fk_odontologos_usuarios`
    FOREIGN KEY (`id_usuario`)
    REFERENCES `odontoasociados`.`usuarios` (`id_usuario`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`registro_clinico`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`registro_clinico` (
  `id_registro_clinico` INT NOT NULL AUTO_INCREMENT,
  `id_historia_clinica` INT NOT NULL,
  `id_usuario_odontologo` INT NOT NULL,
  `id_cita` INT NULL DEFAULT NULL,
  `fecha_registro` DATETIME(6) NOT NULL,
  `motivo_consulta` TEXT NULL DEFAULT NULL,
  `evaluacion` TEXT NULL DEFAULT NULL,
  `diagnostico` TEXT NULL DEFAULT NULL,
  `procedimiento` TEXT NULL DEFAULT NULL,
  `recomendaciones` TEXT NULL DEFAULT NULL,
  PRIMARY KEY (`id_registro_clinico`),
  INDEX `idx_registro_clinico_historia` (`id_historia_clinica` ASC) VISIBLE,
  INDEX `idx_registro_clinico_odontologo` (`id_usuario_odontologo` ASC) VISIBLE,
  INDEX `idx_registro_clinico_cita` (`id_cita` ASC) VISIBLE,
  CONSTRAINT `fk_registro_clinico_cita`
    FOREIGN KEY (`id_cita`)
    REFERENCES `odontoasociados`.`citas` (`id_cita`),
  CONSTRAINT `fk_registro_clinico_historia`
    FOREIGN KEY (`id_historia_clinica`)
    REFERENCES `odontoasociados`.`historia_clinica` (`id_historia_clinica`),
  CONSTRAINT `fk_registro_clinico_odontologo`
    FOREIGN KEY (`id_usuario_odontologo`)
    REFERENCES `odontoasociados`.`odontologos` (`id_usuario`),
  CONSTRAINT `FKqskxau1tx9juxt0w3wdwmkjro`
    FOREIGN KEY (`id_usuario_odontologo`)
    REFERENCES `odontoasociados`.`usuarios` (`id_usuario`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`historial_cambios_clinicos`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`historial_cambios_clinicos` (
  `id_historial_cambio` INT NOT NULL AUTO_INCREMENT,
  `id_registro_clinico` INT NOT NULL,
  `id_usuario_odontologo` INT NOT NULL,
  `fecha_cambio` DATETIME(6) NOT NULL,
  `campo_modificado` VARCHAR(100) NOT NULL,
  `valor_anterior` TEXT NULL DEFAULT NULL,
  `valor_nuevo` TEXT NULL DEFAULT NULL,
  `motivo_cambio` TEXT NULL DEFAULT NULL,
  PRIMARY KEY (`id_historial_cambio`),
  INDEX `idx_historial_cambios_registro` (`id_registro_clinico` ASC) VISIBLE,
  INDEX `idx_historial_cambios_odontologo` (`id_usuario_odontologo` ASC) VISIBLE,
  CONSTRAINT `fk_historial_cambios_odontologo`
    FOREIGN KEY (`id_usuario_odontologo`)
    REFERENCES `odontoasociados`.`odontologos` (`id_usuario`),
  CONSTRAINT `fk_historial_cambios_registro`
    FOREIGN KEY (`id_registro_clinico`)
    REFERENCES `odontoasociados`.`registro_clinico` (`id_registro_clinico`),
  CONSTRAINT `FKjs6v612wxi008mw58rv10lyp7`
    FOREIGN KEY (`id_usuario_odontologo`)
    REFERENCES `odontoasociados`.`usuarios` (`id_usuario`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`permiso`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`permiso` (
  `id_permiso` INT NOT NULL AUTO_INCREMENT,
  `codigo` VARCHAR(80) NOT NULL,
  `descripcion` VARCHAR(255) NULL DEFAULT NULL,
  `estado` BIT(1) NOT NULL,
  `modulo` VARCHAR(50) NOT NULL,
  `nombre` VARCHAR(100) NOT NULL,
  PRIMARY KEY (`id_permiso`),
  UNIQUE INDEX `UK8c7k3y09q0jf18cav2ahenq31` (`codigo` ASC) VISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`rol`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`rol` (
  `id_rol` INT NOT NULL AUTO_INCREMENT,
  `descripcion` VARCHAR(255) NULL DEFAULT NULL,
  `estado` BIT(1) NOT NULL,
  `nombre` VARCHAR(30) NOT NULL,
  PRIMARY KEY (`id_rol`),
  UNIQUE INDEX `UK43kr6s7bts1wqfv43f7jd87kp` (`nombre` ASC) VISIBLE)
ENGINE = InnoDB
AUTO_INCREMENT = 5
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`historial_cambios_permisos`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`historial_cambios_permisos` (
  `id_cambio` INT NOT NULL AUTO_INCREMENT,
  `estado_anterior` BIT(1) NOT NULL,
  `estado_nuevo` BIT(1) NOT NULL,
  `fecha_hora` DATETIME(6) NOT NULL,
  `id_usuario_administrador` INT NOT NULL,
  `id_permiso` INT NOT NULL,
  `id_rol` INT NOT NULL,
  PRIMARY KEY (`id_cambio`),
  INDEX `FKe68r8cpkfbfeb9qy10h273rj5` (`id_usuario_administrador` ASC) VISIBLE,
  INDEX `FKcy8vrlck0c1hswk696yqum78w` (`id_permiso` ASC) VISIBLE,
  INDEX `FKpi7y8u0q54g5428ylecklglyi` (`id_rol` ASC) VISIBLE,
  CONSTRAINT `FKcy8vrlck0c1hswk696yqum78w`
    FOREIGN KEY (`id_permiso`)
    REFERENCES `odontoasociados`.`permiso` (`id_permiso`),
  CONSTRAINT `FKe68r8cpkfbfeb9qy10h273rj5`
    FOREIGN KEY (`id_usuario_administrador`)
    REFERENCES `odontoasociados`.`usuarios` (`id_usuario`),
  CONSTRAINT `FKpi7y8u0q54g5428ylecklglyi`
    FOREIGN KEY (`id_rol`)
    REFERENCES `odontoasociados`.`rol` (`id_rol`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`historial_tratamientos`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`historial_tratamientos` (
  `id_historial` INT NOT NULL AUTO_INCREMENT,
  `id_usuario` INT NOT NULL,
  `id_tratamiento` INT NOT NULL,
  `fecha_realizado` DATE NOT NULL,
  `notas` TEXT NULL DEFAULT NULL,
  PRIMARY KEY (`id_historial`),
  INDEX `fk_historial_tratamientos_tratamientos_idx` (`id_tratamiento` ASC) VISIBLE,
  INDEX `fk_historial_tratamientos_usuarios_idx` (`id_usuario` ASC) VISIBLE,
  CONSTRAINT `fk_historial_tratamientos_tratamientos`
    FOREIGN KEY (`id_tratamiento`)
    REFERENCES `odontoasociados`.`tratamientos` (`id_tratamiento`),
  CONSTRAINT `fk_historial_tratamientos_usuarios`
    FOREIGN KEY (`id_usuario`)
    REFERENCES `odontoasociados`.`usuarios` (`id_usuario`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`notificaciones`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`notificaciones` (
  `id_notificacion` INT NOT NULL AUTO_INCREMENT,
  `id_usuario` INT NOT NULL,
  `mensaje` TEXT NOT NULL,
  `leido` TINYINT NOT NULL,
  `fecha_envio` DATETIME NOT NULL,
  PRIMARY KEY (`id_notificacion`),
  INDEX `fk_notificaciones_idx` (`id_usuario` ASC) VISIBLE,
  CONSTRAINT `fk_notificaciones`
    FOREIGN KEY (`id_usuario`)
    REFERENCES `odontoasociados`.`usuarios` (`id_usuario`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`recepcionistas`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`recepcionistas` (
  `id_usuario` INT NOT NULL,
  `turno` ENUM('manana', 'tarde') NOT NULL,
  `oficina` VARCHAR(255) NOT NULL,
  PRIMARY KEY (`id_usuario`),
  CONSTRAINT `fk_recepcionista`
    FOREIGN KEY (`id_usuario`)
    REFERENCES `odontoasociados`.`usuarios` (`id_usuario`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`rol_permiso`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`rol_permiso` (
  `id_rol_permiso` INT NOT NULL AUTO_INCREMENT,
  `activo` BIT(1) NOT NULL,
  `fecha_modificacion` DATETIME(6) NOT NULL,
  `modificado_por` INT NULL DEFAULT NULL,
  `id_permiso` INT NOT NULL,
  `id_rol` INT NOT NULL,
  PRIMARY KEY (`id_rol_permiso`),
  UNIQUE INDEX `uk_rol_permiso` (`id_rol` ASC, `id_permiso` ASC) VISIBLE,
  INDEX `FKnfw7pn1hjiiaiuqh1rbxt471y` (`modificado_por` ASC) VISIBLE,
  INDEX `FKrhxhgw05bdvokfrpppumlfh5d` (`id_permiso` ASC) VISIBLE,
  CONSTRAINT `FKnfw7pn1hjiiaiuqh1rbxt471y`
    FOREIGN KEY (`modificado_por`)
    REFERENCES `odontoasociados`.`usuarios` (`id_usuario`),
  CONSTRAINT `FKrhxhgw05bdvokfrpppumlfh5d`
    FOREIGN KEY (`id_permiso`)
    REFERENCES `odontoasociados`.`permiso` (`id_permiso`),
  CONSTRAINT `FKsxc3d8lmtj7em6n8j0wl4jwco`
    FOREIGN KEY (`id_rol`)
    REFERENCES `odontoasociados`.`rol` (`id_rol`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`tratamiento_paciente`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`tratamiento_paciente` (
  `id_tratamiento_paciente` INT NOT NULL AUTO_INCREMENT,
  `id_usuario_paciente` INT NOT NULL,
  `id_tratamiento` INT NOT NULL,
  `id_usuario_odontologo` INT NOT NULL,
  `id_cita` INT NULL DEFAULT NULL,
  `fecha_inicio` DATE NOT NULL,
  `fecha_fin` DATE NULL DEFAULT NULL,
  `estado` VARCHAR(20) NOT NULL DEFAULT 'pendiente',
  `observaciones` TEXT NULL DEFAULT NULL,
  PRIMARY KEY (`id_tratamiento_paciente`),
  INDEX `idx_tratamiento_paciente_paciente` (`id_usuario_paciente` ASC) VISIBLE,
  INDEX `idx_tratamiento_paciente_tratamiento` (`id_tratamiento` ASC) VISIBLE,
  INDEX `idx_tratamiento_paciente_odontologo` (`id_usuario_odontologo` ASC) VISIBLE,
  INDEX `idx_tratamiento_paciente_cita` (`id_cita` ASC) VISIBLE,
  CONSTRAINT `fk_tratamiento_paciente_cita`
    FOREIGN KEY (`id_cita`)
    REFERENCES `odontoasociados`.`citas` (`id_cita`),
  CONSTRAINT `fk_tratamiento_paciente_odontologo`
    FOREIGN KEY (`id_usuario_odontologo`)
    REFERENCES `odontoasociados`.`odontologos` (`id_usuario`),
  CONSTRAINT `fk_tratamiento_paciente_paciente`
    FOREIGN KEY (`id_usuario_paciente`)
    REFERENCES `odontoasociados`.`pacientes` (`id_usuario`),
  CONSTRAINT `fk_tratamiento_paciente_tratamiento`
    FOREIGN KEY (`id_tratamiento`)
    REFERENCES `odontoasociados`.`tratamientos` (`id_tratamiento`),
  CONSTRAINT `FKa3qtjavdriqohjjavkq7f1uap`
    FOREIGN KEY (`id_usuario_odontologo`)
    REFERENCES `odontoasociados`.`usuarios` (`id_usuario`),
  CONSTRAINT `FKs5ft0mv3d3p5bubnoo7p5y2vj`
    FOREIGN KEY (`id_usuario_paciente`)
    REFERENCES `odontoasociados`.`usuarios` (`id_usuario`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `odontoasociados`.`usuario_rol`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `odontoasociados`.`usuario_rol` (
  `id_usuario_rol` INT NOT NULL AUTO_INCREMENT,
  `fecha_asignacion` DATETIME(6) NOT NULL,
  `asignado_por` INT NULL DEFAULT NULL,
  `id_rol` INT NOT NULL,
  `id_usuario` INT NOT NULL,
  PRIMARY KEY (`id_usuario_rol`),
  UNIQUE INDEX `uk_usuario_rol_usuario` (`id_usuario` ASC) VISIBLE,
  INDEX `FKpl7bn0okx54eqxn01imr4vq8c` (`asignado_por` ASC) VISIBLE,
  INDEX `FKkxcv7htfnm9x1wkofnud0ewql` (`id_rol` ASC) VISIBLE,
  CONSTRAINT `FKkxcv7htfnm9x1wkofnud0ewql`
    FOREIGN KEY (`id_rol`)
    REFERENCES `odontoasociados`.`rol` (`id_rol`),
  CONSTRAINT `FKoy2l8ky4vnjbh9vli3h3bmr9i`
    FOREIGN KEY (`id_usuario`)
    REFERENCES `odontoasociados`.`usuarios` (`id_usuario`),
  CONSTRAINT `FKpl7bn0okx54eqxn01imr4vq8c`
    FOREIGN KEY (`asignado_por`)
    REFERENCES `odontoasociados`.`usuarios` (`id_usuario`))
ENGINE = InnoDB
AUTO_INCREMENT = 16
DEFAULT CHARACTER SET = utf8mb3;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
