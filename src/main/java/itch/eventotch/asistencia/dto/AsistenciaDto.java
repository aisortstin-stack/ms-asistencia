package itch.eventotch.asistencia.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AsistenciaDto {
    private Long id;
    private Long inscripcionId;
    private Long eventoId;
    private Long estudianteId;
    private Integer diasAsistidos;
    private Integer totalDiasEvento;
    private LocalDateTime ultimaFechaEntrada;
    private String historialAsistencias;
    private String metodoValidacion;
}