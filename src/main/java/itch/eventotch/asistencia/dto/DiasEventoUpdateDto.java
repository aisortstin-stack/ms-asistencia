package itch.eventotch.asistencia.dto;

import lombok.Data;
import java.util.List;

@Data
public class DiasEventoUpdateDto {
	// Rrecibe lista completa de días vigentes
	private List<String> vigentes;
}