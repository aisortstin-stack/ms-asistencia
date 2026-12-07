-- =====================================================================
-- ms-asistencia · Script DDL de la base de datos
-- Motor: MySQL 8.4 (InnoDB, utf8mb4)
--
-- Es el mismo esquema que Flyway crea al arrancar el micro
-- (src/main/resources/db/migration/V1__init.sql).
-- Si se ejecuta este script a mano, Flyway detecta la tabla y no la vuelve a crear.
--
-- Llaves foraneas: cada microservicio tiene su propia base de datos
-- (patron "una base por servicio"). La inscripcion, el evento y el usuario
-- viven en las bases de ms-inscripciones, ms-eventos y ms-usuarios, por eso
-- estas columnas son llaves foraneas LOGICAS: se validan llamando a esos
-- micros por REST (Feign) y no con FOREIGN KEY de MySQL, que no puede cruzar bases.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS db_asistencia
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE db_asistencia;

-- Asistencia acumulada de una inscripcion (una fila por inscripcion).
-- metodo_validacion: QR | MANUAL
-- historial_asistencias: fechas y horas de cada entrada registrada
-- estatus: 1 = activo, 0 = borrado logico
CREATE TABLE IF NOT EXISTS asistencias (
    id                    BIGINT       NOT NULL AUTO_INCREMENT,
    inscripcion_id        BIGINT       NOT NULL COMMENT 'FK logica -> ms-inscripciones.inscripciones.id',
    evento_id             BIGINT       NOT NULL COMMENT 'FK logica -> ms-eventos.eventos.id',
    estudiante_id         BIGINT       NOT NULL COMMENT 'FK logica -> ms-usuarios.usuarios.id',
    dias_asistidos        INT          NOT NULL DEFAULT 0,
    total_dias_evento     INT          NOT NULL DEFAULT 1,
    ultima_fecha_entrada  DATETIME     NULL,
    historial_asistencias TEXT         NULL,
    metodo_validacion     VARCHAR(10)  NOT NULL,
    estatus               INT          NOT NULL DEFAULT 1,
    CONSTRAINT pk_asistencias PRIMARY KEY (id),
    CONSTRAINT uq_asistencia_inscripcion UNIQUE (inscripcion_id)
) ENGINE = InnoDB;

CREATE INDEX idx_asistencia_evento ON asistencias (evento_id);
