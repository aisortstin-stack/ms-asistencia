package itch.eventotch.asistencia.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import feign.Param;
import itch.eventotch.asistencia.entity.Asistencia;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Long> {
	Optional<Asistencia> findByInscripcionId(Long inscripcionId);

	List<Asistencia> findByEventoIdAndEstatus(Long eventoId, Integer estatus);

	@Modifying
	@Transactional
	@Query("UPDATE Asistencia a SET a.totalDiasEvento = :totalDias WHERE a.eventoId = :eventoId AND a.estatus = 1")
	int actualizarTotalDiasEvento(@Param("eventoId") Long eventoId, @Param("totalDias") Integer totalDias);

	// NUEVO: asistencias activas de un estudiante
	List<Asistencia> findByEstudianteIdAndEstatus(Long estudianteId, Integer estatus);

	// NUEVO (opcional pero recomendado): asistencias de un estudiante en un evento
	List<Asistencia> findByEstudianteIdAndEventoIdAndEstatus(Long estudianteId, Long eventoId, Integer estatus);
}