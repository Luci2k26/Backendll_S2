package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ConsultaRequest;
import com.petsalud.backendpetsalud.dto.RegistroResponse;
import com.petsalud.backendpetsalud.service.ExpedienteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/expedientes")
public class ExpedienteController {

	private final ExpedienteService expedienteService;

	public ExpedienteController(ExpedienteService expedienteService) {
		this.expedienteService = expedienteService;
	}

	@GetMapping("/mascota/{mascotaId}/registros")
	public List<RegistroResponse> registros(@PathVariable Long mascotaId, Authentication auth) {
		return expedienteService.obtenerRegistros(mascotaId, auth.getName()).stream()
				.map(RegistroResponse::from).toList();
	}

	@PostMapping("/mascota/{mascotaId}/registros")
	public ResponseEntity<RegistroResponse> registrar(@PathVariable Long mascotaId,
			@RequestBody ConsultaRequest consulta, Authentication auth) {
		var registro = expedienteService.registrarConsulta(mascotaId, auth.getName(), consulta);
		return ResponseEntity.status(HttpStatus.CREATED).body(RegistroResponse.from(registro));
	}
}
