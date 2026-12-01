package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.model.Venta;

public record VentaResponse(Long id, int total, int puntosGenerados) {

	public static VentaResponse from(Venta venta) {
		return new VentaResponse(venta.getId(), venta.getTotal(), venta.puntosGenerados());
	}
}
