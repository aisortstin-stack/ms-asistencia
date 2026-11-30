package itch.eventotch.asistencia.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import itch.eventotch.asistencia.config.UsuarioAutenticado;
import itch.eventotch.asistencia.dto.AsistenciaDto;
import itch.eventotch.asistencia.dto.DiasEventoUpdateDto;
import itch.eventotch.asistencia.service.AsistenciaService;
import lombok.AllArgsConstructor;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/asistencias")
public class AsistenciaController {

	private AsistenciaService asistenciaService;

	@PostMapping
	public ResponseEntity<AsistenciaDto> registrar(@RequestBody AsistenciaDto asistenciaDto) {
		AsistenciaDto saved = asistenciaService.registrarAsistencia(asistenciaDto);
		return new ResponseEntity<>(saved, HttpStatus.CREATED);
	}

	@GetMapping("/{id}")
	public ResponseEntity<AsistenciaDto> getById(@PathVariable Long id,
			@AuthenticationPrincipal UsuarioAutenticado yo) {
		AsistenciaDto dto = asistenciaService.getAsistenciaById(id);
		if (!yo.esDuenoOAdmin(dto.getEstudianteId()) && !"ORGANIZADOR".equals(yo.rol())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No es tu asistencia");
		}
		return ResponseEntity.ok(dto);
	}

	@PatchMapping("/evento/{eventoId}/dias")
	public ResponseEntity<Void> actualizarDiasEvento(@PathVariable Long eventoId,
			@RequestBody DiasEventoUpdateDto dto) {
		asistenciaService.actualizarDiasEvento(eventoId, dto);
		return ResponseEntity.ok().build();
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable Long id) {
		asistenciaService.deleteAsistencia(id);
		return ResponseEntity.ok("Asistencia eliminada correctamente con el ID: " + id);
	}

	// ver asistencia por alumno
	@GetMapping("/estudiante/{estudianteId}")
	public ResponseEntity<List<AsistenciaDto>> getByEstudiante(@PathVariable Long estudianteId,
			@AuthenticationPrincipal UsuarioAutenticado yo) {
		boolean esDocente = "DOCENTE".equals(yo.rol());
		boolean esOrganizador = "ORGANIZADOR".equals(yo.rol());
		if (!yo.esDuenoOAdmin(estudianteId) && !esOrganizador && !esDocente) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo puedes ver tus propias asistencias");
		}
		return ResponseEntity.ok(asistenciaService.getAsistenciasByEstudiante(estudianteId));
	}

	// ver asistencia de un alumno en un evento
	@GetMapping("/estudiante/{estudianteId}/evento/{eventoId}")
	public ResponseEntity<List<AsistenciaDto>> getByEstudianteYEvento(@PathVariable Long estudianteId,
			@PathVariable Long eventoId, @AuthenticationPrincipal UsuarioAutenticado yo) {
		boolean esDocente = "DOCENTE".equals(yo.rol());
		boolean esOrganizador = "ORGANIZADOR".equals(yo.rol());
		if (!yo.esDuenoOAdmin(estudianteId) && !esOrganizador && !esDocente) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo puedes ver tus propias asistencias");
		}
		return ResponseEntity.ok(asistenciaService.getAsistenciasByEstudianteYEvento(estudianteId, eventoId));
	}

	@GetMapping("/evento/{eventoId}")
	public ResponseEntity<List<AsistenciaDto>> getByEvento(@PathVariable Long eventoId,
			@AuthenticationPrincipal UsuarioAutenticado yo) {
		if (!"ORGANIZADOR".equals(yo.rol()) && !"DOCENTE".equals(yo.rol()) && !yo.esAdministrador()) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
					"Solo organizadores y docentes pueden ver asistencias por evento");
		}
		return ResponseEntity.ok(asistenciaService.getAsistenciasByEvento(eventoId));
	}
}