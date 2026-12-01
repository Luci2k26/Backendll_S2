package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.VentaRequest;
import com.petsalud.backendpetsalud.dto.VentaResponse;
import com.petsalud.backendpetsalud.service.VentaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ventas")
public class VentaController {

	private final VentaService ventaService;

	public VentaController(VentaService ventaService) {
		this.ventaService = ventaService;
	}

	@PostMapping
	public ResponseEntity<VentaResponse> registrar(@RequestBody VentaRequest request) {
		var venta = ventaService.registrar(request.clienteId(), request.items());
		return ResponseEntity.status(HttpStatus.CREATED).body(VentaResponse.from(venta));
	}
}
