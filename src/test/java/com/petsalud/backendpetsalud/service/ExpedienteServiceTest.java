package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.ConsultaRequest;
import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.model.ExpedienteMedico;
import com.petsalud.backendpetsalud.model.Mascota;
import com.petsalud.backendpetsalud.model.RegistroMedico;
import com.petsalud.backendpetsalud.model.Rol;
import com.petsalud.backendpetsalud.model.Usuario;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ExpedienteService")
class ExpedienteServiceTest {

	@Mock
	private ExpedienteMedicoRepository expedienteRepository;
	@Mock
	private MascotaRepository mascotaRepository;
	@Mock
	private UsuarioRepository usuarioRepository;
	@InjectMocks
	private ExpedienteService service;

	private Mascota mascota;
	private ExpedienteMedico expediente;
	private Usuario veterinario;
	private Usuario cliente;

	@BeforeEach
	void setUp() {
		mascota = new Mascota("Firulais", "Perro", "Labrador", 4);
		expediente = new ExpedienteMedico(mascota);
		veterinario = new Usuario("vet", "x", "Dra. Vet", Rol.VETERINARIO);
		cliente = new Usuario("cli", "x", "Cliente", Rol.CLIENTE);
	}

	@Test
	@DisplayName("El veterinario obtiene el historial de la mascota")
	void veterinarioLeeHistorial() {
		expediente.registrarConsulta(veterinario, "Otitis", "Gotas", "x");
		when(usuarioRepository.findByUsername("vet")).thenReturn(Optional.of(veterinario));
		when(expedienteRepository.findByMascotaId(1L)).thenReturn(Optional.of(expediente));

		List<RegistroMedico> registros = service.obtenerRegistros(1L, "vet");

		assertEquals(1, registros.size());
	}

	@Test
	@DisplayName("Error: un cliente no puede leer el historial")
	void clienteNoLeeHistorial() {
		when(usuarioRepository.findByUsername("cli")).thenReturn(Optional.of(cliente));
		when(expedienteRepository.findByMascotaId(1L)).thenReturn(Optional.of(expediente));

		assertThrows(SecurityException.class, () -> service.obtenerRegistros(1L, "cli"));
	}

	@Test
	@DisplayName("Error: usuario no registrado o expediente inexistente")
	void usuarioOExpedienteInexistente() {
		when(usuarioRepository.findByUsername("fantasma")).thenReturn(Optional.empty());
		assertThrows(SecurityException.class, () -> service.obtenerRegistros(1L, "fantasma"));

		when(usuarioRepository.findByUsername("vet")).thenReturn(Optional.of(veterinario));
		when(expedienteRepository.findByMascotaId(2L)).thenReturn(Optional.empty());
		assertThrows(RecursoNoEncontradoException.class, () -> service.obtenerRegistros(2L, "vet"));
	}

	@Test
	@DisplayName("Registra una consulta en el expediente existente")
	void registrarConsultaEnExpedienteExistente() {
		when(usuarioRepository.findByUsername("vet")).thenReturn(Optional.of(veterinario));
		when(expedienteRepository.findByMascotaId(1L)).thenReturn(Optional.of(expediente));

		RegistroMedico r = service.registrarConsulta(1L, "vet", new ConsultaRequest("Otitis", "Gotas", "x"));

		assertEquals("Otitis", r.getDiagnostico());
		verify(expedienteRepository).save(expediente);
	}

	@Test
	@DisplayName("Crea el expediente si la mascota aún no tiene uno")
	void registrarConsultaCreaExpediente() {
		when(usuarioRepository.findByUsername("vet")).thenReturn(Optional.of(veterinario));
		when(expedienteRepository.findByMascotaId(1L)).thenReturn(Optional.empty());
		when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));

		RegistroMedico r = service.registrarConsulta(1L, "vet", new ConsultaRequest("Alergia", "Antihistamínico", "y"));

		assertEquals("Alergia", r.getDiagnostico());
	}

	@Test
	@DisplayName("Error: no se puede crear expediente para una mascota inexistente")
	void registrarConsultaMascotaInexistente() {
		when(usuarioRepository.findByUsername("vet")).thenReturn(Optional.of(veterinario));
		when(expedienteRepository.findByMascotaId(9L)).thenReturn(Optional.empty());
		when(mascotaRepository.findById(9L)).thenReturn(Optional.empty());

		assertThrows(RecursoNoEncontradoException.class,
				() -> service.registrarConsulta(9L, "vet", new ConsultaRequest("a", "b", "c")));
	}
}
