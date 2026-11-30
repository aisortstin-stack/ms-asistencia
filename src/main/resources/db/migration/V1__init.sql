CREATE TABLE asistencias (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inscripcion_id BIGINT NOT NULL,
    evento_id BIGINT NOT NULL,
    estudiante_id BIGINT NOT NULL,
    dias_asistidos INT NOT NULL DEFAULT 0,
    total_dias_evento INT NOT NULL DEFAULT 1,
    ultima_fecha_entrada DATETIME NULL,
    historial_asistencias TEXT NULL,
    metodo_validacion VARCHAR(10) NOT NULL,
    estatus INT NOT NULL DEFAULT 1,             
    CONSTRAINT uq_asistencia_inscripcion UNIQUE (inscripcion_id)
);

CREATE INDEX idx_asistencia_evento ON asistencias(evento_id);