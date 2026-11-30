package itch.eventotch.asistencia.service;

import java.util.List;

import itch.eventotch.asistencia.dto.AsistenciaDto;
import itch.eventotch.asistencia.dto.DiasEventoUpdateDto;

public interface AsistenciaService {
	AsistenciaDto registrarAsistencia(AsistenciaDto asistenciaDto);

	AsistenciaDto getAsistenciaById(Long id);

	List<AsistenciaDto> getAsistenciasByEvento(Long eventoId);

	void deleteAsistencia(Long id);

	void actualizarDiasEvento(Long eventoId, DiasEventoUpdateDto dto);

	List<AsistenciaDto> getAsistenciasByEstudiante(Long estudianteId);

	List<AsistenciaDto> getAsistenciasByEstudianteYEvento(Long estudianteId, Long eventoId);

}