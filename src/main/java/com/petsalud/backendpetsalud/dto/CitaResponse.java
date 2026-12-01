package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.model.Cita;
import com.petsalud.backendpetsalud.model.EstadoCita;

import java.time.LocalDateTime;

public record CitaResponse(Long id, Long mascotaId, Long veterinarioId, LocalDateTime fechaHora, EstadoCita estado) {

	public static CitaResponse from(Cita cita) {
		return new CitaResponse(cita.getId(), cita.getMascota().getId(), cita.getVeterinario().getId(),
				cita.getFechaHora(), cita.getEstado());
	}
}
