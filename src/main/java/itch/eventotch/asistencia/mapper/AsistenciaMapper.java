package itch.eventotch.asistencia.mapper;

import itch.eventotch.asistencia.dto.AsistenciaDto;
import itch.eventotch.asistencia.entity.Asistencia;

public class AsistenciaMapper {

    public static AsistenciaDto mapToDto(Asistencia a) {
        return new AsistenciaDto(
            a.getId(), a.getInscripcionId(), a.getEventoId(), a.getEstudianteId(),
            a.getDiasAsistidos(), a.getTotalDiasEvento(), a.getUltimaFechaEntrada(),
            a.getHistorialAsistencias(), a.getMetodoValidacion()
        );
    }

    public static Asistencia mapToEntity(AsistenciaDto d) {
        Asistencia a = new Asistencia();
        a.setId(d.getId());
        a.setInscripcionId(d.getInscripcionId());
        a.setEventoId(d.getEventoId());
        a.setEstudianteId(d.getEstudianteId());
        a.setDiasAsistidos(d.getDiasAsistidos());
        a.setTotalDiasEvento(d.getTotalDiasEvento());
        a.setUltimaFechaEntrada(d.getUltimaFechaEntrada());
        a.setHistorialAsistencias(d.getHistorialAsistencias());
        a.setMetodoValidacion(d.getMetodoValidacion());
        a.setEstatus(1);
        return a;
    }
}