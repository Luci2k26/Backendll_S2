package com.petsalud.backendpetsalud.dto;

import java.util.List;

public record VentaRequest(Long clienteId, List<ItemVenta> items) {
}
