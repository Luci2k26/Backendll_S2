package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.CitaRequest;
import com.petsalud.backendpetsalud.dto.CitaResponse;
import com.petsalud.backendpetsalud.service.CitaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/citas")
public class CitaController {

	private final CitaService citaService;

	public CitaController(CitaService citaService) {
		this.citaService = citaService;
	}

	@PostMapping
	public ResponseEntity<CitaResponse> agendar(@RequestBody CitaRequest request) {
		var cita = citaService.agendar(request.mascotaId(), request.veterinarioId(), request.fechaHora());
		return ResponseEntity.status(HttpStatus.CREATED).body(CitaResponse.from(cita));
	}

	@GetMapping("/{id}")
	public CitaResponse obtener(@PathVariable Long id) {
		return CitaResponse.from(citaService.buscar(id));
	}

	@PutMapping("/{id}/cancelar")
	public CitaResponse cancelar(@PathVariable Long id) {
		return CitaResponse.from(citaService.cancelar(id));
	}

	@PutMapping("/{id}/completar")
	public CitaResponse completar(@PathVariable Long id) {
		return CitaResponse.from(citaService.completar(id));
	}
}
