package itch.eventotch.asistencia.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
@Table(name = "asistencias")
public class Asistencia {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "inscripcion_id", nullable = false, unique = true) 
    private Long inscripcionId;

    @Column(name = "evento_id", nullable = false)
    private Long eventoId;

    @Column(name = "estudiante_id", nullable = false)
    private Long estudianteId;

    @Column(name = "dias_asistidos", nullable = false)
    private Integer diasAsistidos;

    @Column(name = "total_dias_evento", nullable = false)
    private Integer totalDiasEvento;

    @Column(name = "ultima_fecha_entrada")
    private LocalDateTime ultimaFechaEntrada;

    // Guarda el JSON con todas las fechas exactas
    @Column(name = "historial_asistencias", columnDefinition = "TEXT")
    private String historialAsistencias;

    @Column(name = "metodo_validacion", nullable = false, length = 10)
    private String metodoValidacion;

    @Column(name = "estatus", nullable = false)
    private Integer estatus;
}