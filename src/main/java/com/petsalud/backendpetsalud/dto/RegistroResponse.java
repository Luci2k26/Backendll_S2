package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.model.RegistroMedico;

import java.time.LocalDateTime;

public record RegistroResponse(Long id, LocalDateTime fecha, String diagnostico, String tratamiento,
		String descripcion) {

	public static RegistroResponse from(RegistroMedico r) {
		return new RegistroResponse(r.getId(), r.getFecha(), r.getDiagnostico(), r.getTratamiento(),
				r.getDescripcion());
	}
}
