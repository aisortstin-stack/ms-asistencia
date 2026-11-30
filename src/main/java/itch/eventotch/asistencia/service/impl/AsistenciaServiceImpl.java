package itch.eventotch.asistencia.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import itch.eventotch.asistencia.client.AgendaClient;
import itch.eventotch.asistencia.client.InscripcionesClient;
import itch.eventotch.asistencia.dto.AsistenciaDto;
import itch.eventotch.asistencia.dto.DiasEventoUpdateDto;
import itch.eventotch.asistencia.dto.InscripcionExternaDto;
import itch.eventotch.asistencia.dto.ReservaExternaDto;
import itch.eventotch.asistencia.entity.Asistencia;
import itch.eventotch.asistencia.mapper.AsistenciaMapper;
import itch.eventotch.asistencia.repository.AsistenciaRepository;
import itch.eventotch.asistencia.service.AsistenciaService;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AsistenciaServiceImpl implements AsistenciaService {

	private AsistenciaRepository asistenciaRepository;
	private InscripcionesClient inscripcionesClient;
	private AgendaClient agendaClient;

	@Override
	@Transactional
	public AsistenciaDto registrarAsistencia(AsistenciaDto dto) {
		System.out.println(
				">>> [ASISTENCIA] Intentando registrar asistencia para Inscripción: " + dto.getInscripcionId());

		InscripcionExternaDto inscripcion;
		try {
			System.out.println(">>> [ASISTENCIA] Consultando a ms-inscripciones...");
			inscripcion = inscripcionesClient.getInscripcionById(dto.getInscripcionId());
			System.out.println(">>> [ASISTENCIA] Inscripción validada. Estado: " + inscripcion.getEstado());
		} catch (Exception e) {
			System.err.println("❌ [ASISTENCIA] ERROR al consultar ms-inscripciones:");
			e.printStackTrace();
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Inscripción no encontrada");
		}

		if (dto.getEstudianteId() == null || dto.getEventoId() == null
				|| !inscripcion.getEstudianteId().equals(dto.getEstudianteId())
				|| !inscripcion.getEventoId().equals(dto.getEventoId())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Los datos de la asistencia no coinciden con la inscripción");
		}

		if ("CANCELADO".equalsIgnoreCase(inscripcion.getEstado())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "La inscripción está cancelada");
		}

		// Verifica que el evento exista en agenda
		int totalDiasEvento = 1;
		List<ReservaExternaDto> reservas;
		try {
			System.out.println(">>> [ASISTENCIA] Consultando a ms-agenda para validar el evento: " + dto.getEventoId());
			reservas = agendaClient.getReservasByEvento(dto.getEventoId());

			// Si Agenda no devuelve ninguna reserva, el evento no existe o no tiene días
			if (reservas == null || reservas.isEmpty()) {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND,
						"El evento no existe o no tiene días agendados.");
			}
			System.out.println(">>> [ASISTENCIA] Agenda devolvió " + reservas.size() + " reservas.");
		} catch (ResponseStatusException e) {
			throw e;
		} catch (Exception e) {
			System.err.println("❌ [ASISTENCIA] ERROR al consultar ms-agenda:");
			e.printStackTrace();
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
					"No se pudo consultar la agenda para validar el evento.");
		}

		// Si el total de días viene del QR, usamos ese. Si no, lo calculamos con las
		// reservas que ya obtuvimos.
		if (dto.getTotalDiasEvento() != null && dto.getTotalDiasEvento() > 0) {
			totalDiasEvento = dto.getTotalDiasEvento();
			System.out.println(">>> [ASISTENCIA] Total días recibidos desde el QR: " + totalDiasEvento);
		} else {
			long dias = reservas.stream().filter(r -> "RESERVADA".equalsIgnoreCase(r.getEstado()))
					.map(ReservaExternaDto::getFecha).distinct().count();
			totalDiasEvento = (int) Math.max(dias, 1);
			System.out.println(">>> [ASISTENCIA] Días calculados manualmente por Agenda: " + totalDiasEvento);
		}

		LocalDateTime ahora = LocalDateTime.now();
		LocalDate hoy = ahora.toLocalDate();

		Optional<Asistencia> existente = asistenciaRepository.findByInscripcionId(dto.getInscripcionId());
		Asistencia asistencia;

		if (existente.isPresent()) {
			asistencia = existente.get();
			System.out.println(">>> [ASISTENCIA] El estudiante ya tiene asistencias previas. Días asistidos: "
					+ asistencia.getDiasAsistidos());

			if (asistencia.getUltimaFechaEntrada() != null
					&& asistencia.getUltimaFechaEntrada().toLocalDate().equals(hoy)) {
				throw new ResponseStatusException(HttpStatus.CONFLICT,
						"El estudiante ya registró su asistencia el día de hoy");
			}

			if (asistencia.getDiasAsistidos() >= totalDiasEvento) {
				throw new ResponseStatusException(HttpStatus.CONFLICT,
						"El estudiante ya ha asistido a todos los días del evento (" + totalDiasEvento + " días).");
			}

			asistencia.setDiasAsistidos(asistencia.getDiasAsistidos() + 1);
			asistencia.setTotalDiasEvento(totalDiasEvento);
			asistencia.setUltimaFechaEntrada(ahora);

			String nuevoHistorial = asistencia.getHistorialAsistencias() == null ? "[\"" + ahora + "\"]"
					: asistencia.getHistorialAsistencias().replace("]", ", \"" + ahora + "\"]");
			asistencia.setHistorialAsistencias(nuevoHistorial);
			asistencia.setMetodoValidacion(dto.getMetodoValidacion());
			System.out.println(">>> [ASISTENCIA] Asistencia actualizada a día " + asistencia.getDiasAsistidos());

		} else {
			asistencia = new Asistencia();
			asistencia.setInscripcionId(dto.getInscripcionId());
			asistencia.setEventoId(dto.getEventoId());
			asistencia.setEstudianteId(dto.getEstudianteId());
			asistencia.setDiasAsistidos(1);
			asistencia.setTotalDiasEvento(totalDiasEvento);
			asistencia.setUltimaFechaEntrada(ahora);
			asistencia.setHistorialAsistencias("[\"" + ahora + "\"]");
			asistencia.setMetodoValidacion(dto.getMetodoValidacion());
			asistencia.setEstatus(1);
			System.out.println(">>> [ASISTENCIA] Nuevo registro de asistencia creado.");
		}

		return AsistenciaMapper.mapToDto(asistenciaRepository.save(asistencia));
	}

	@Override
	public AsistenciaDto getAsistenciaById(Long id) {
		Asistencia a = asistenciaRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Asistencia no encontrada"));
		return AsistenciaMapper.mapToDto(a);
	}

	@Override
	public List<AsistenciaDto> getAsistenciasByEvento(Long eventoId) {
		return asistenciaRepository.findByEventoIdAndEstatus(eventoId, 1).stream().map(AsistenciaMapper::mapToDto)
				.collect(Collectors.toList());
	}

	@Override
	public void deleteAsistencia(Long id) {
		if (!asistenciaRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Asistencia no encontrada");
		}
		asistenciaRepository.deleteById(id);
	}

	@Override
	@Transactional
	public void actualizarDiasEvento(Long eventoId, DiasEventoUpdateDto dto) {
		System.out.println(">>> [ASISTENCIA] Recibida actualización de días para el Evento: " + eventoId);

		// Validamos que vengan días vigentes
		int totalDias = (dto.getVigentes() != null) ? dto.getVigentes().size() : 0;

		// Si por alguna razón quedó en 0 (se cancelaron todos los días), lo dejamos en
		// 1 para evitar errores
		if (totalDias == 0) {
			totalDias = 1;
		}

		System.out.println(">>> [ASISTENCIA] Nuevo total de días calculado: " + totalDias);

		// Actualizamos a todos los alumnos que tengan asistencia en ese evento
		int actualizados = asistenciaRepository.actualizarTotalDiasEvento(eventoId, totalDias);

		System.out.println(">>> [ASISTENCIA] Se actualizaron " + actualizados + " registros de asistencia.");
	}

	@Override
	public List<AsistenciaDto> getAsistenciasByEstudiante(Long estudianteId) {
		return asistenciaRepository.findByEstudianteIdAndEstatus(estudianteId, 1).stream()
				.map(AsistenciaMapper::mapToDto).collect(Collectors.toList());
	}

	@Override
	public List<AsistenciaDto> getAsistenciasByEstudianteYEvento(Long estudianteId, Long eventoId) {
		return asistenciaRepository.findByEstudianteIdAndEventoIdAndEstatus(estudianteId, eventoId, 1).stream()
				.map(AsistenciaMapper::mapToDto).collect(Collectors.toList());
	}
}