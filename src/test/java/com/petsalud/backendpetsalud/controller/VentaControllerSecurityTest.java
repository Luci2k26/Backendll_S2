package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.exception.StockInsuficienteException;
import com.petsalud.backendpetsalud.model.CategoriaProducto;
import com.petsalud.backendpetsalud.model.Producto;
import com.petsalud.backendpetsalud.model.Propietario;
import com.petsalud.backendpetsalud.model.Venta;
import com.petsalud.backendpetsalud.security.SecurityConfig;
import com.petsalud.backendpetsalud.service.VentaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VentaController.class)
@Import(SecurityConfig.class)
@DisplayName("Seguridad por rol: /api/ventas")
class VentaControllerSecurityTest {

	private static final String BODY = "{\"clienteId\":1,\"items\":[{\"productoId\":5,\"cantidad\":2}]}";

	@Autowired
	private MockMvc mvc;
	@MockBean
	private VentaService ventaService;

	private Venta venta() {
		Venta v = new Venta(new Propietario("Ana Pérez", "ana@correo.cl"));
		v.agregarProducto(new Producto("Antiparasitario", CategoriaProducto.MEDICAMENTOS, 12000, 10, 2), 2);
		v.setId(9L);
		return v;
	}

	@Test
	@DisplayName("Sin credenciales responde 401")
	void sinAutenticacion() throws Exception {
		mvc.perform(post("/api/ventas").contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@WithMockUser(roles = "CLIENTE")
	@DisplayName("CLIENTE registra una compra (201) con total y puntos")
	void clienteCompra() throws Exception {
		when(ventaService.registrar(anyLong(), any())).thenReturn(venta());
		mvc.perform(post("/api/ventas").contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.total").value(24000))
				.andExpect(jsonPath("$.puntosGenerados").value(24));
	}

	@Test
	@WithMockUser(roles = "VETERINARIO")
	@DisplayName("VETERINARIO no puede registrar ventas (403)")
	void veterinarioDenegado() throws Exception {
		mvc.perform(post("/api/ventas").contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(roles = "ADMINISTRADOR")
	@DisplayName("Stock insuficiente se traduce a 409")
	void stockInsuficiente() throws Exception {
		when(ventaService.registrar(anyLong(), any())).thenThrow(new StockInsuficienteException("Correa", 1, 5));
		mvc.perform(post("/api/ventas").contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isConflict());
	}
}
