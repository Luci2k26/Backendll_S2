package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.model.Cita;
import com.petsalud.backendpetsalud.model.Mascota;
import com.petsalud.backendpetsalud.model.Rol;
import com.petsalud.backendpetsalud.model.Usuario;
import com.petsalud.backendpetsalud.security.SecurityConfig;
import com.petsalud.backendpetsalud.service.CitaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CitaController.class)
@Import(SecurityConfig.class)
@DisplayName("Seguridad por rol: /api/citas")
class CitaControllerSecurityTest {

	private static final String BODY = "{\"mascotaId\":1,\"veterinarioId\":2,\"fechaHora\":\"2035-01-01T10:00:00\"}";

	@Autowired
	private MockMvc mvc;
	@MockBean
	private CitaService citaService;

	private Cita cita;

	@BeforeEach
	void setUp() {
		Mascota mascota = new Mascota("Firulais", "Perro", "Labrador", 4);
		mascota.setId(1L);
		Usuario vet = new Usuario("vet", "x", "Dra. Vet", Rol.VETERINARIO);
		vet.setId(2L);
		cita = Cita.programar(mascota, vet, LocalDateTime.now().plusDays(1));
		cita.setId(7L);
		when(citaService.agendar(any(), any(), any())).thenReturn(cita);
		when(citaService.buscar(anyLong())).thenReturn(cita);
		when(citaService.cancelar(anyLong())).thenReturn(cita);
		when(citaService.completar(anyLong())).thenReturn(cita);
	}

	@Test
	@DisplayName("Sin credenciales responde 401")
	void sinAutenticacion() throws Exception {
		mvc.perform(post("/api/citas").contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isUnauthorized());
		mvc.perform(get("/api/citas/7")).andExpect(status().isUnauthorized());
	}

	@Test
	@WithMockUser(roles = "CLIENTE")
	@DisplayName("CLIENTE puede agendar (201) y la respuesta refleja la cita")
	void clienteAgenda() throws Exception {
		mvc.perform(post("/api/citas").contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(7))
				.andExpect(jsonPath("$.estado").value("AGENDADA"));
	}

	@Test
	@WithMockUser(roles = "ADMINISTRADOR")
	@DisplayName("ADMINISTRADOR puede agendar y completar")
	void adminAgendaYCompleta() throws Exception {
		mvc.perform(post("/api/citas").contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isCreated());
		mvc.perform(put("/api/citas/7/completar")).andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = "VETERINARIO")
	@DisplayName("VETERINARIO no puede agendar (403) pero sí completar (200)")
	void veterinarioNoAgendaPeroCompleta() throws Exception {
		mvc.perform(post("/api/citas").contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isForbidden());
		mvc.perform(put("/api/citas/7/completar")).andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = "CLIENTE")
	@DisplayName("CLIENTE puede cancelar (200) pero no completar (403)")
	void clienteCancelaPeroNoCompleta() throws Exception {
		mvc.perform(put("/api/citas/7/cancelar")).andExpect(status().isOk());
		mvc.perform(put("/api/citas/7/completar")).andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(roles = "VETERINARIO")
	@DisplayName("VETERINARIO no puede cancelar citas (403)")
	void veterinarioNoCancela() throws Exception {
		mvc.perform(put("/api/citas/7/cancelar")).andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(roles = "CLIENTE")
	@DisplayName("Cualquier usuario autenticado consulta una cita (200)")
	void consultaAutenticada() throws Exception {
		mvc.perform(get("/api/citas/7")).andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = "CLIENTE")
	@DisplayName("Conflicto de horario se traduce a 409")
	void conflictoDeHorario() throws Exception {
		when(citaService.agendar(any(), any(), any())).thenThrow(new IllegalStateException("horario ocupado"));
		mvc.perform(post("/api/citas").contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.error").value("horario ocupado"));
	}
}
