package itch.eventotch.asistencia.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ReservaExternaDto {
    private Long id;
    private Long eventoId;
    private Long espacioId;
    private LocalDate fecha;
    private String horaInicio;
    private String horaFin;
    private String estado;
}