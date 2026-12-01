package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.model.Rol;
import com.petsalud.backendpetsalud.model.Usuario;
import com.petsalud.backendpetsalud.model.RegistroMedico;
import com.petsalud.backendpetsalud.security.SecurityConfig;
import com.petsalud.backendpetsalud.service.ExpedienteService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ExpedienteController.class)
@Import(SecurityConfig.class)
@DisplayName("Seguridad por rol: /api/expedientes")
class ExpedienteControllerSecurityTest {

	private static final String URL = "/api/expedientes/mascota/1/registros";
	private static final String BODY = "{\"diagnostico\":\"Otitis\",\"tratamiento\":\"Gotas\",\"descripcion\":\"Control\"}";

	@Autowired
	private MockMvc mvc;
	@MockBean
	private ExpedienteService expedienteService;

	private RegistroMedico registro() {
		return new RegistroMedico(new Usuario("vet", "x", "Dra. Vet", Rol.VETERINARIO), "Otitis", "Gotas", "Control");
	}

	@Test
	@DisplayName("Sin credenciales responde 401")
	void sinAutenticacion() throws Exception {
		mvc.perform(get(URL)).andExpect(status().isUnauthorized());
	}

	@Test
	@WithMockUser(roles = "CLIENTE")
	@DisplayName("CLIENTE no accede a expedientes médicos (403 en lectura y escritura)")
	void clienteDenegado() throws Exception {
		mvc.perform(get(URL)).andExpect(status().isForbidden());
		mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "vet", roles = "VETERINARIO")
	@DisplayName("VETERINARIO lee el historial (200)")
	void veterinarioLee() throws Exception {
		when(expedienteService.obtenerRegistros(anyLong(), anyString())).thenReturn(List.of(registro()));
		mvc.perform(get(URL))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].diagnostico").value("Otitis"));
	}

	@Test
	@WithMockUser(username = "vet", roles = "VETERINARIO")
	@DisplayName("VETERINARIO registra una consulta (201)")
	void veterinarioRegistra() throws Exception {
		when(expedienteService.registrarConsulta(anyLong(), anyString(), any())).thenReturn(registro());
		mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.tratamiento").value("Gotas"));
	}

	@Test
	@WithMockUser(username = "admin", roles = "ADMINISTRADOR")
	@DisplayName("ADMINISTRADOR puede leer el historial (200)")
	void adminLee() throws Exception {
		when(expedienteService.obtenerRegistros(anyLong(), anyString())).thenReturn(List.of());
		mvc.perform(get(URL)).andExpect(status().isOk());
	}

	@Test
	@WithMockUser(username = "vet", roles = "VETERINARIO")
	@DisplayName("Datos inválidos se traducen a 400")
	void datosInvalidos() throws Exception {
		when(expedienteService.registrarConsulta(anyLong(), anyString(), any()))
				.thenThrow(new IllegalArgumentException("El diagnóstico es obligatorio"));
		mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isBadRequest());
	}
}
