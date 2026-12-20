CREATE DATABASE  IF NOT EXISTS `odontoasociados` /*!40100 DEFAULT CHARACTER SET utf8mb3 */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `odontoasociados`;
-- MySQL dump 10.13  Distrib 8.0.38, for Win64 (x86_64)
--
-- Host: localhost    Database: odontoasociados
-- ------------------------------------------------------
-- Server version	8.0.39

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `administradores`
--

DROP TABLE IF EXISTS `administradores`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `administradores` (
  `id_usuario` int NOT NULL,
  `area_cargo` varchar(255) DEFAULT NULL,
  `nivel_acceso` int DEFAULT NULL,
  PRIMARY KEY (`id_usuario`),
  CONSTRAINT `fk_administradores` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `administradores`
--

LOCK TABLES `administradores` WRITE;
/*!40000 ALTER TABLE `administradores` DISABLE KEYS */;
INSERT INTO `administradores` VALUES (10,'servidor',1);
/*!40000 ALTER TABLE `administradores` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `citas`
--

DROP TABLE IF EXISTS `citas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `citas` (
  `id_cita` int NOT NULL AUTO_INCREMENT,
  `id_usuario_paciente` int NOT NULL,
  `id_usuario_odontologo` int NOT NULL,
  `fecha` date NOT NULL,
  `estado` varchar(20) NOT NULL,
  `hora` time NOT NULL,
  `motivo` text,
  `id_usuario_registro` int DEFAULT NULL,
  PRIMARY KEY (`id_cita`),
  KEY `id_usuario_odontologo_idx` (`id_usuario_odontologo`),
  KEY `id_usuario_paciente_idx` (`id_usuario_paciente`),
  KEY `fk_citas_usuario_registro` (`id_usuario_registro`),
  CONSTRAINT `fk_citas_usuario_registro` FOREIGN KEY (`id_usuario_registro`) REFERENCES `usuarios` (`id_usuario`),
  CONSTRAINT `fk_id_usuario_odontologo` FOREIGN KEY (`id_usuario_odontologo`) REFERENCES `usuarios` (`id_usuario`) ON DELETE CASCADE,
  CONSTRAINT `fk_id_usuario_paciente` FOREIGN KEY (`id_usuario_paciente`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `citas`
--

LOCK TABLES `citas` WRITE;
/*!40000 ALTER TABLE `citas` DISABLE KEYS */;
INSERT INTO `citas` VALUES (1,1,3,'2026-04-14','cancelada','12:01:00','',NULL),(2,1,3,'2026-04-15','pendiente','09:00:00','',NULL),(3,1,6,'2026-04-15','pendiente','08:00:00','',NULL),(4,1,3,'2026-04-20','pendiente','10:00:00','',NULL),(5,1,4,'2026-04-15','cancelada','08:00:00','',NULL),(6,1,3,'2026-04-15','pendiente','08:30:00','',NULL),(7,1,3,'2026-04-15','pendiente','09:30:00','',NULL),(8,1,4,'2026-04-15','pendiente','08:30:00','',NULL),(9,1,4,'2026-04-15','cancelada','09:00:00','',NULL),(10,1,3,'2026-04-15','pendiente','10:00:00','',NULL),(11,1,4,'2026-04-15','pendiente','10:00:00','',NULL),(12,1,6,'2026-04-15','pendiente','14:00:00','',NULL),(13,1,3,'2026-04-20','pendiente','13:00:00','',NULL),(14,1,5,'2026-04-22','cancelada','14:00:00','',NULL),(15,1,4,'2026-04-22','pendiente','08:00:00','',NULL),(16,1,3,'2026-04-23','pendiente','13:00:00','',NULL),(17,1,4,'2026-04-22','pendiente','10:00:00','',NULL),(18,1,3,'2026-04-30','pendiente','16:00:00','',NULL),(19,1,6,'2026-04-22','pendiente','13:00:00','',NULL),(20,1,4,'2026-04-23','pendiente','09:00:00','',NULL),(21,1,6,'2026-04-21','pendiente','16:00:00','',NULL),(22,1,8,'2026-04-21','pendiente','16:30:00','',NULL),(23,1,5,'2026-04-22','pendiente','09:00:00','',NULL),(24,1,8,'2026-04-22','cancelada','15:00:00','',NULL);
/*!40000 ALTER TABLE `citas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `citas_tratamientos`
--

DROP TABLE IF EXISTS `citas_tratamientos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `citas_tratamientos` (
  `id_cita` int NOT NULL,
  `id_tratamiento` int NOT NULL,
  PRIMARY KEY (`id_cita`,`id_tratamiento`),
  KEY `fk_citas_tratamientos_tratamiento_idx` (`id_tratamiento`),
  CONSTRAINT ` fk_citas_tratamientos_cita` FOREIGN KEY (`id_cita`) REFERENCES `citas` (`id_cita`),
  CONSTRAINT `fk_citas_tratamientos_tratamiento` FOREIGN KEY (`id_tratamiento`) REFERENCES `tratamientos` (`id_tratamiento`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `citas_tratamientos`
--

LOCK TABLES `citas_tratamientos` WRITE;
/*!40000 ALTER TABLE `citas_tratamientos` DISABLE KEYS */;
INSERT INTO `citas_tratamientos` VALUES (2,1),(5,1),(8,1),(9,1),(12,1),(15,1),(16,1),(17,1),(20,1),(21,1),(22,1),(23,1),(1,2),(3,2),(10,2),(11,2),(13,2),(19,2),(24,2),(1,3),(4,4),(6,4),(7,4),(18,4),(14,5);
/*!40000 ALTER TABLE `citas_tratamientos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `facturas`
--

DROP TABLE IF EXISTS `facturas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `facturas` (
  `id_factura` int NOT NULL AUTO_INCREMENT,
  `id_cita` int NOT NULL,
  `fecha_emision` date NOT NULL,
  `total` decimal(10,2) NOT NULL,
  `id_metodo_pago` int NOT NULL,
  PRIMARY KEY (`id_factura`),
  KEY `id_cita_idx` (`id_cita`),
  KEY `fk_facturas_metodospago_idx` (`id_metodo_pago`),
  CONSTRAINT `fk_facturas_metodospago` FOREIGN KEY (`id_metodo_pago`) REFERENCES `metodos_pago` (`id_metodo_pago`),
  CONSTRAINT `fk_id_cita_factura` FOREIGN KEY (`id_cita`) REFERENCES `citas` (`id_cita`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `facturas`
--

LOCK TABLES `facturas` WRITE;
/*!40000 ALTER TABLE `facturas` DISABLE KEYS */;
/*!40000 ALTER TABLE `facturas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `facturas_tratamientos`
--

DROP TABLE IF EXISTS `facturas_tratamientos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `facturas_tratamientos` (
  `id_factura` int NOT NULL,
  `id_tratamiento` int NOT NULL,
  `cantidad` int NOT NULL,
  `subtotal` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id_factura`,`id_tratamiento`),
  KEY `id_tratamiento_idx` (`id_tratamiento`),
  CONSTRAINT `fk_id_factura_facturatratamiento` FOREIGN KEY (`id_factura`) REFERENCES `facturas` (`id_factura`),
  CONSTRAINT `fk_id_tratamiento_facturatratamiento` FOREIGN KEY (`id_tratamiento`) REFERENCES `tratamientos` (`id_tratamiento`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `facturas_tratamientos`
--

LOCK TABLES `facturas_tratamientos` WRITE;
/*!40000 ALTER TABLE `facturas_tratamientos` DISABLE KEYS */;
/*!40000 ALTER TABLE `facturas_tratamientos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `historia_clinica`
--

DROP TABLE IF EXISTS `historia_clinica`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `historia_clinica` (
  `id_historia_clinica` int NOT NULL AUTO_INCREMENT,
  `id_usuario_paciente` int NOT NULL,
  `fecha_creacion` datetime(6) NOT NULL,
  `fecha_actualizacion` datetime(6) DEFAULT NULL,
  `observaciones_generales` text,
  PRIMARY KEY (`id_historia_clinica`),
  UNIQUE KEY `uk_historia_clinica_paciente` (`id_usuario_paciente`),
  CONSTRAINT `fk_historia_clinica_paciente` FOREIGN KEY (`id_usuario_paciente`) REFERENCES `pacientes` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `historia_clinica`
--

LOCK TABLES `historia_clinica` WRITE;
/*!40000 ALTER TABLE `historia_clinica` DISABLE KEYS */;
/*!40000 ALTER TABLE `historia_clinica` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `historial_cambios_clinicos`
--

DROP TABLE IF EXISTS `historial_cambios_clinicos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `historial_cambios_clinicos` (
  `id_historial_cambio` int NOT NULL AUTO_INCREMENT,
  `id_registro_clinico` int NOT NULL,
  `id_usuario_odontologo` int NOT NULL,
  `fecha_cambio` datetime(6) NOT NULL,
  `campo_modificado` varchar(100) NOT NULL,
  `valor_anterior` text,
  `valor_nuevo` text,
  `motivo_cambio` text,
  PRIMARY KEY (`id_historial_cambio`),
  KEY `idx_historial_cambios_registro` (`id_registro_clinico`),
  KEY `idx_historial_cambios_odontologo` (`id_usuario_odontologo`),
  CONSTRAINT `fk_historial_cambios_odontologo` FOREIGN KEY (`id_usuario_odontologo`) REFERENCES `odontologos` (`id_usuario`),
  CONSTRAINT `fk_historial_cambios_registro` FOREIGN KEY (`id_registro_clinico`) REFERENCES `registro_clinico` (`id_registro_clinico`),
  CONSTRAINT `FKjs6v612wxi008mw58rv10lyp7` FOREIGN KEY (`id_usuario_odontologo`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `historial_cambios_clinicos`
--

LOCK TABLES `historial_cambios_clinicos` WRITE;
/*!40000 ALTER TABLE `historial_cambios_clinicos` DISABLE KEYS */;
/*!40000 ALTER TABLE `historial_cambios_clinicos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `historial_cambios_permisos`
--

DROP TABLE IF EXISTS `historial_cambios_permisos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `historial_cambios_permisos` (
  `id_cambio` int NOT NULL AUTO_INCREMENT,
  `estado_anterior` bit(1) NOT NULL,
  `estado_nuevo` bit(1) NOT NULL,
  `fecha_hora` datetime(6) NOT NULL,
  `id_usuario_administrador` int NOT NULL,
  `id_permiso` int NOT NULL,
  `id_rol` int NOT NULL,
  PRIMARY KEY (`id_cambio`),
  KEY `FKe68r8cpkfbfeb9qy10h273rj5` (`id_usuario_administrador`),
  KEY `FKcy8vrlck0c1hswk696yqum78w` (`id_permiso`),
  KEY `FKpi7y8u0q54g5428ylecklglyi` (`id_rol`),
  CONSTRAINT `FKcy8vrlck0c1hswk696yqum78w` FOREIGN KEY (`id_permiso`) REFERENCES `permiso` (`id_permiso`),
  CONSTRAINT `FKe68r8cpkfbfeb9qy10h273rj5` FOREIGN KEY (`id_usuario_administrador`) REFERENCES `usuarios` (`id_usuario`),
  CONSTRAINT `FKpi7y8u0q54g5428ylecklglyi` FOREIGN KEY (`id_rol`) REFERENCES `rol` (`id_rol`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `historial_cambios_permisos`
--

LOCK TABLES `historial_cambios_permisos` WRITE;
/*!40000 ALTER TABLE `historial_cambios_permisos` DISABLE KEYS */;
/*!40000 ALTER TABLE `historial_cambios_permisos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `historial_tratamientos`
--

DROP TABLE IF EXISTS `historial_tratamientos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `historial_tratamientos` (
  `id_historial` int NOT NULL AUTO_INCREMENT,
  `id_usuario` int NOT NULL,
  `id_tratamiento` int NOT NULL,
  `fecha_realizado` date NOT NULL,
  `notas` text,
  PRIMARY KEY (`id_historial`),
  KEY `fk_historial_tratamientos_tratamientos_idx` (`id_tratamiento`),
  KEY `fk_historial_tratamientos_usuarios_idx` (`id_usuario`),
  CONSTRAINT `fk_historial_tratamientos_tratamientos` FOREIGN KEY (`id_tratamiento`) REFERENCES `tratamientos` (`id_tratamiento`),
  CONSTRAINT `fk_historial_tratamientos_usuarios` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `historial_tratamientos`
--

LOCK TABLES `historial_tratamientos` WRITE;
/*!40000 ALTER TABLE `historial_tratamientos` DISABLE KEYS */;
/*!40000 ALTER TABLE `historial_tratamientos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `metodos_pago`
--

DROP TABLE IF EXISTS `metodos_pago`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `metodos_pago` (
  `id_metodo_pago` int NOT NULL AUTO_INCREMENT,
  `nombre_metodo` varchar(45) NOT NULL,
  PRIMARY KEY (`id_metodo_pago`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `metodos_pago`
--

LOCK TABLES `metodos_pago` WRITE;
/*!40000 ALTER TABLE `metodos_pago` DISABLE KEYS */;
/*!40000 ALTER TABLE `metodos_pago` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notificaciones`
--

DROP TABLE IF EXISTS `notificaciones`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notificaciones` (
  `id_notificacion` int NOT NULL AUTO_INCREMENT,
  `id_usuario` int NOT NULL,
  `mensaje` text NOT NULL,
  `leido` tinyint NOT NULL,
  `fecha_envio` datetime NOT NULL,
  PRIMARY KEY (`id_notificacion`),
  KEY `fk_notificaciones_idx` (`id_usuario`),
  CONSTRAINT `fk_notificaciones` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notificaciones`
--

LOCK TABLES `notificaciones` WRITE;
/*!40000 ALTER TABLE `notificaciones` DISABLE KEYS */;
/*!40000 ALTER TABLE `notificaciones` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `odontologos`
--

DROP TABLE IF EXISTS `odontologos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `odontologos` (
  `id_usuario` int NOT NULL,
  `especialidad` varchar(255) DEFAULT NULL,
  `numero_licencia` varchar(255) DEFAULT NULL,
  `trayectoria_profesional` int DEFAULT NULL,
  PRIMARY KEY (`id_usuario`),
  CONSTRAINT `fk_odontologos_usuarios` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `odontologos`
--

LOCK TABLES `odontologos` WRITE;
/*!40000 ALTER TABLE `odontologos` DISABLE KEYS */;
INSERT INTO `odontologos` VALUES (3,'Odontopediatría, Ortodoncia, Estética Dental','LIC-7788',10),(4,'Cirugía Oral, Implantología, Periodoncia','LIC-9900',12),(5,'Endodoncia, Rehabilitación Oral, Radiología','LIC-1122',8),(6,'Odontología General','LIC-3344',5),(8,'Extracción','mcd-564',3);
/*!40000 ALTER TABLE `odontologos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pacientes`
--

DROP TABLE IF EXISTS `pacientes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pacientes` (
  `id_usuario` int NOT NULL,
  `grupo_sanguineo` varchar(255) DEFAULT NULL,
  `alergias` text,
  `medicamento_alergia` text,
  `eps` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id_usuario`),
  CONSTRAINT `fk_pacientes_usuarios` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pacientes`
--

LOCK TABLES `pacientes` WRITE;
/*!40000 ALTER TABLE `pacientes` DISABLE KEYS */;
INSERT INTO `pacientes` VALUES (1,'O+','tiene alergias','Anestesia','Sura'),(2,'AB+','ningua','','Sanitas'),(7,'O-','ninguna','','Sura');
/*!40000 ALTER TABLE `pacientes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `permiso`
--

DROP TABLE IF EXISTS `permiso`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `permiso` (
  `id_permiso` int NOT NULL AUTO_INCREMENT,
  `codigo` varchar(80) NOT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `estado` bit(1) NOT NULL,
  `modulo` varchar(50) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  PRIMARY KEY (`id_permiso`),
  UNIQUE KEY `UK8c7k3y09q0jf18cav2ahenq31` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `permiso`
--

LOCK TABLES `permiso` WRITE;
/*!40000 ALTER TABLE `permiso` DISABLE KEYS */;
/*!40000 ALTER TABLE `permiso` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `recepcionistas`
--

DROP TABLE IF EXISTS `recepcionistas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `recepcionistas` (
  `id_usuario` int NOT NULL,
  `turno` enum('manana','tarde') NOT NULL,
  `oficina` varchar(255) NOT NULL,
  PRIMARY KEY (`id_usuario`),
  CONSTRAINT `fk_recepcionista` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `recepcionistas`
--

LOCK TABLES `recepcionistas` WRITE;
/*!40000 ALTER TABLE `recepcionistas` DISABLE KEYS */;
INSERT INTO `recepcionistas` VALUES (9,'manana','Principal');
/*!40000 ALTER TABLE `recepcionistas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `registro_clinico`
--

DROP TABLE IF EXISTS `registro_clinico`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `registro_clinico` (
  `id_registro_clinico` int NOT NULL AUTO_INCREMENT,
  `id_historia_clinica` int NOT NULL,
  `id_usuario_odontologo` int NOT NULL,
  `id_cita` int DEFAULT NULL,
  `fecha_registro` datetime(6) NOT NULL,
  `motivo_consulta` text,
  `evaluacion` text,
  `diagnostico` text,
  `procedimiento` text,
  `recomendaciones` text,
  PRIMARY KEY (`id_registro_clinico`),
  KEY `idx_registro_clinico_historia` (`id_historia_clinica`),
  KEY `idx_registro_clinico_odontologo` (`id_usuario_odontologo`),
  KEY `idx_registro_clinico_cita` (`id_cita`),
  CONSTRAINT `fk_registro_clinico_cita` FOREIGN KEY (`id_cita`) REFERENCES `citas` (`id_cita`),
  CONSTRAINT `fk_registro_clinico_historia` FOREIGN KEY (`id_historia_clinica`) REFERENCES `historia_clinica` (`id_historia_clinica`),
  CONSTRAINT `fk_registro_clinico_odontologo` FOREIGN KEY (`id_usuario_odontologo`) REFERENCES `odontologos` (`id_usuario`),
  CONSTRAINT `FKqskxau1tx9juxt0w3wdwmkjro` FOREIGN KEY (`id_usuario_odontologo`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `registro_clinico`
--

LOCK TABLES `registro_clinico` WRITE;
/*!40000 ALTER TABLE `registro_clinico` DISABLE KEYS */;
/*!40000 ALTER TABLE `registro_clinico` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rol`
--

DROP TABLE IF EXISTS `rol`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rol` (
  `id_rol` int NOT NULL AUTO_INCREMENT,
  `descripcion` varchar(255) DEFAULT NULL,
  `estado` bit(1) NOT NULL,
  `nombre` varchar(30) NOT NULL,
  PRIMARY KEY (`id_rol`),
  UNIQUE KEY `UK43kr6s7bts1wqfv43f7jd87kp` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rol`
--

LOCK TABLES `rol` WRITE;
/*!40000 ALTER TABLE `rol` DISABLE KEYS */;
INSERT INTO `rol` VALUES (1,'Usuario que consulta sus citas y su información clínica.',_binary '','paciente'),(2,'Profesional encargado de la atención y gestión clínica.',_binary '','odontologo'),(3,'Personal encargado de la gestión administrativa de citas.',_binary '','recepcionista'),(4,'Usuario encargado de administrar cuentas y permisos.',_binary '','administrador');
/*!40000 ALTER TABLE `rol` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rol_permiso`
--

DROP TABLE IF EXISTS `rol_permiso`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rol_permiso` (
  `id_rol_permiso` int NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `fecha_modificacion` datetime(6) NOT NULL,
  `modificado_por` int DEFAULT NULL,
  `id_permiso` int NOT NULL,
  `id_rol` int NOT NULL,
  PRIMARY KEY (`id_rol_permiso`),
  UNIQUE KEY `uk_rol_permiso` (`id_rol`,`id_permiso`),
  KEY `FKnfw7pn1hjiiaiuqh1rbxt471y` (`modificado_por`),
  KEY `FKrhxhgw05bdvokfrpppumlfh5d` (`id_permiso`),
  CONSTRAINT `FKnfw7pn1hjiiaiuqh1rbxt471y` FOREIGN KEY (`modificado_por`) REFERENCES `usuarios` (`id_usuario`),
  CONSTRAINT `FKrhxhgw05bdvokfrpppumlfh5d` FOREIGN KEY (`id_permiso`) REFERENCES `permiso` (`id_permiso`),
  CONSTRAINT `FKsxc3d8lmtj7em6n8j0wl4jwco` FOREIGN KEY (`id_rol`) REFERENCES `rol` (`id_rol`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rol_permiso`
--

LOCK TABLES `rol_permiso` WRITE;
/*!40000 ALTER TABLE `rol_permiso` DISABLE KEYS */;
/*!40000 ALTER TABLE `rol_permiso` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tratamiento_paciente`
--

DROP TABLE IF EXISTS `tratamiento_paciente`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tratamiento_paciente` (
  `id_tratamiento_paciente` int NOT NULL AUTO_INCREMENT,
  `id_usuario_paciente` int NOT NULL,
  `id_tratamiento` int NOT NULL,
  `id_usuario_odontologo` int NOT NULL,
  `id_cita` int DEFAULT NULL,
  `fecha_inicio` date NOT NULL,
  `fecha_fin` date DEFAULT NULL,
  `estado` varchar(20) NOT NULL DEFAULT 'pendiente',
  `observaciones` text,
  PRIMARY KEY (`id_tratamiento_paciente`),
  KEY `idx_tratamiento_paciente_paciente` (`id_usuario_paciente`),
  KEY `idx_tratamiento_paciente_tratamiento` (`id_tratamiento`),
  KEY `idx_tratamiento_paciente_odontologo` (`id_usuario_odontologo`),
  KEY `idx_tratamiento_paciente_cita` (`id_cita`),
  CONSTRAINT `fk_tratamiento_paciente_cita` FOREIGN KEY (`id_cita`) REFERENCES `citas` (`id_cita`),
  CONSTRAINT `fk_tratamiento_paciente_odontologo` FOREIGN KEY (`id_usuario_odontologo`) REFERENCES `odontologos` (`id_usuario`),
  CONSTRAINT `fk_tratamiento_paciente_paciente` FOREIGN KEY (`id_usuario_paciente`) REFERENCES `pacientes` (`id_usuario`),
  CONSTRAINT `fk_tratamiento_paciente_tratamiento` FOREIGN KEY (`id_tratamiento`) REFERENCES `tratamientos` (`id_tratamiento`),
  CONSTRAINT `FKa3qtjavdriqohjjavkq7f1uap` FOREIGN KEY (`id_usuario_odontologo`) REFERENCES `usuarios` (`id_usuario`),
  CONSTRAINT `FKs5ft0mv3d3p5bubnoo7p5y2vj` FOREIGN KEY (`id_usuario_paciente`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tratamiento_paciente`
--

LOCK TABLES `tratamiento_paciente` WRITE;
/*!40000 ALTER TABLE `tratamiento_paciente` DISABLE KEYS */;
/*!40000 ALTER TABLE `tratamiento_paciente` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tratamientos`
--

DROP TABLE IF EXISTS `tratamientos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tratamientos` (
  `id_tratamiento` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `descripcion` text,
  `costo` double NOT NULL,
  `duracion_minutos` int NOT NULL DEFAULT '30',
  PRIMARY KEY (`id_tratamiento`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tratamientos`
--

LOCK TABLES `tratamientos` WRITE;
/*!40000 ALTER TABLE `tratamientos` DISABLE KEYS */;
INSERT INTO `tratamientos` VALUES (1,'Examen oral','Revisión inicial general',90000,30),(2,'Limpieza dental','Limpieza profesional',150000,45),(3,'Extracción','Remoción de pieza dental',250000,90),(4,'Ortodoncia','Corrección dental con brackets',3500000,45),(5,'Endodoncia','Tratamiento de conductos',280000,60),(6,'Blanqueamiento','Blanqueamiento dental',99000,90);
/*!40000 ALTER TABLE `tratamientos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario_rol`
--

DROP TABLE IF EXISTS `usuario_rol`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario_rol` (
  `id_usuario_rol` int NOT NULL AUTO_INCREMENT,
  `fecha_asignacion` datetime(6) NOT NULL,
  `asignado_por` int DEFAULT NULL,
  `id_rol` int NOT NULL,
  `id_usuario` int NOT NULL,
  PRIMARY KEY (`id_usuario_rol`),
  UNIQUE KEY `uk_usuario_rol_usuario` (`id_usuario`),
  KEY `FKpl7bn0okx54eqxn01imr4vq8c` (`asignado_por`),
  KEY `FKkxcv7htfnm9x1wkofnud0ewql` (`id_rol`),
  CONSTRAINT `FKkxcv7htfnm9x1wkofnud0ewql` FOREIGN KEY (`id_rol`) REFERENCES `rol` (`id_rol`),
  CONSTRAINT `FKoy2l8ky4vnjbh9vli3h3bmr9i` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`),
  CONSTRAINT `FKpl7bn0okx54eqxn01imr4vq8c` FOREIGN KEY (`asignado_por`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario_rol`
--

LOCK TABLES `usuario_rol` WRITE;
/*!40000 ALTER TABLE `usuario_rol` DISABLE KEYS */;
INSERT INTO `usuario_rol` VALUES (1,'2026-04-12 00:00:00.000000',NULL,1,1),(2,'2026-04-12 00:00:00.000000',NULL,1,2),(3,'2026-04-12 00:00:00.000000',NULL,2,3),(4,'2026-04-12 00:00:00.000000',NULL,2,4),(5,'2026-04-12 00:00:00.000000',NULL,2,5),(6,'2026-04-12 00:00:00.000000',NULL,2,6),(7,'2026-04-13 00:00:00.000000',NULL,1,7),(8,'2026-04-17 00:00:00.000000',NULL,2,8),(9,'2026-04-17 00:00:00.000000',NULL,3,9),(10,'2026-04-19 00:00:00.000000',NULL,4,10);
/*!40000 ALTER TABLE `usuario_rol` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuarios`
--

DROP TABLE IF EXISTS `usuarios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuarios` (
  `id_usuario` int NOT NULL AUTO_INCREMENT,
  `nombre_usuario` varchar(100) NOT NULL,
  `clave` varchar(255) NOT NULL,
  `rol` enum('paciente','odontologo','recepcionista','administrador') NOT NULL,
  `nombres` varchar(100) NOT NULL,
  `apellidos` varchar(100) NOT NULL,
  `documento` varchar(30) NOT NULL,
  `correo` varchar(150) NOT NULL,
  `telefono` varchar(20) NOT NULL,
  `fecha_registro` datetime(6) NOT NULL,
  `estado` bit(1) NOT NULL,
  PRIMARY KEY (`id_usuario`),
  UNIQUE KEY `unique_documento` (`documento`),
  UNIQUE KEY `uk_usuarios_documento` (`documento`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuarios`
--

LOCK TABLES `usuarios` WRITE;
/*!40000 ALTER TABLE `usuarios` DISABLE KEYS */;
INSERT INTO `usuarios` VALUES (1,'Ana Marcela','$2a$10$ecu7qe4VxbMmiae4D7xFxuT3s0VX.d5nLMfyxTrDeqbkI3F6WitYq','paciente','Ana Marcela','Muñoz Sanchez','12345678','example@gmail.com','200140000','2026-04-12 00:00:00.000000',_binary '\0'),(2,'Ana Marcela','$2a$10$uc2p776HCnML6d8SbZ5dauPJYVp5IOS08TpP9S5QKgzZPV.k4VC2O','paciente','Ana Marcela','Ramirez Velez','785210','example@gmail.com','3123468465','2026-04-12 00:00:00.000000',_binary '\0'),(3,'lgomez','$2a$10$u6DhfHib8zqqhBY7s8oqAeYseRzVWot/dgwDLTxfbSTdT.lYb1wcm','odontologo','Laura','Gómez','1001','laura@clinica.com','300111','2026-04-12 00:00:00.000000',_binary '\0'),(4,'jechavarria','$2a$10$U.hhG.HcT4J7E6qV/r.tj.96fhhoXnBDmRHL13yX6dWT89bOZqAFu','odontologo','James','Echavarría','1002','james@clinica.com','300222','2026-04-12 00:00:00.000000',_binary '\0'),(5,'smartinez','$2a$10$AVjpc.nuQqQ2zs7yFboTk.vaJZR1IkZZJnPPV4Pw3qRn2K112Ykbu','odontologo','Sara','Martínez','1003','sara@clinica.com','300333','2026-04-12 00:00:00.000000',_binary '\0'),(6,'crodriguez','$2a$10$g4XUKBnvy3AeSho8G0qVkeCP0rfdRkM.0tmrx0hHu2To9Tpme8rz6','odontologo','Carlos','Rodríguez','1004','carlos@clinica.com','300444','2026-04-12 00:00:00.000000',_binary '\0'),(7,'Gustavo','$2a$10$YQWEn7GTqtdGV9Ww9xRDOO9v3bJnD4eyS9.PfD/BNnEUQOS0I./bS','paciente','Gustavo','Barreda Gomez','9999999','example5@gmail.com','30245971','2026-04-13 00:00:00.000000',_binary '\0'),(8,'Alvaro','$2a$10$S93EBr/AzoUvT1xz/rCcJOE1SPtYhk0K4ZOaJabCgNap3KpaWCqUO','odontologo','Alvaro','Hincapie Castañeda','12345568','example82@gmail.com','5555','2026-04-17 00:00:00.000000',_binary '\0'),(9,'Gabriela','$2a$10$EnFvZZLN6YRET4nlhPJ.2.bhhSoNFiMcQZZ2MEYypZkc5L.Sxz04S','recepcionista','Gabriela','Zapata Pineda','44444','example333@gmail.com','11111111','2026-04-17 00:00:00.000000',_binary '\0'),(10,'Admin1','$2a$10$X1KA9DvgyNUiweAfO5AojuEZwWBrpPPEm/52ZFA/dylwVuio0sdk6','administrador','Admin','Admin','0000','example10@gmail.com','2540000','2026-04-19 00:00:00.000000',_binary '');
/*!40000 ALTER TABLE `usuarios` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'odontoasociados'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-20 12:21:30
