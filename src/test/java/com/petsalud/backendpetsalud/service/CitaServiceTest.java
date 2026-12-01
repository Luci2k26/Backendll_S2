package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.model.Cita;
import com.petsalud.backendpetsalud.model.EstadoCita;
import com.petsalud.backendpetsalud.model.Mascota;
import com.petsalud.backendpetsalud.model.Rol;
import com.petsalud.backendpetsalud.model.Usuario;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CitaService")
class CitaServiceTest {

	@Mock
	private CitaRepository citaRepository;
	@Mock
	private MascotaRepository mascotaRepository;
	@Mock
	private UsuarioRepository usuarioRepository;
	@InjectMocks
	private CitaService service;

	private Mascota mascota;
	private Usuario veterinario;
	private LocalDateTime fecha;

	@BeforeEach
	void setUp() {
		mascota = new Mascota("Firulais", "Perro", "Labrador", 4);
		mascota.setId(1L);
		veterinario = new Usuario("vet", "x", "Dra. Vet", Rol.VETERINARIO);
		veterinario.setId(2L);
		fecha = LocalDateTime.now().plusDays(3);
	}

	@Test
	@DisplayName("Agenda una cita cuando el horario del veterinario está libre")
	void agendarExitoso() {
		when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
		when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
		when(citaRepository.existsByVeterinarioIdAndFechaHoraAndEstado(2L, fecha, EstadoCita.AGENDADA))
				.thenReturn(false);
		when(citaRepository.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));

		Cita cita = service.agendar(1L, 2L, fecha);

		assertEquals(EstadoCita.AGENDADA, cita.getEstado());
		verify(citaRepository).save(cita);
	}

	@Test
	@DisplayName("Error: conflicto de horario del veterinario no guarda la cita")
	void agendarConflictoDeHorario() {
		when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
		when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
		when(citaRepository.existsByVeterinarioIdAndFechaHoraAndEstado(2L, fecha, EstadoCita.AGENDADA))
				.thenReturn(true);

		assertThrows(IllegalStateException.class, () -> service.agendar(1L, 2L, fecha));
		verify(citaRepository, never()).save(any(Cita.class));
	}

	@Test
	@DisplayName("Error: mascota inexistente")
	void mascotaNoExiste() {
		when(mascotaRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(RecursoNoEncontradoException.class, () -> service.agendar(99L, 2L, fecha));
	}

	@Test
	@DisplayName("Error: veterinario inexistente")
	void veterinarioNoExiste() {
		when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
		when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(RecursoNoEncontradoException.class, () -> service.agendar(1L, 99L, fecha));
	}

	@Test
	@DisplayName("Error: el usuario asignado no es veterinario")
	void usuarioNoEsVeterinario() {
		Usuario cliente = new Usuario("cli", "x", "Cliente", Rol.CLIENTE);
		cliente.setId(3L);
		when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
		when(usuarioRepository.findById(3L)).thenReturn(Optional.of(cliente));

		assertThrows(IllegalArgumentException.class, () -> service.agendar(1L, 3L, fecha));
		verify(citaRepository, never()).save(any(Cita.class));
	}

	@Test
	@DisplayName("Completa y cancela citas existentes")
	void completarYCancelar() {
		Cita paraCompletar = Cita.programar(mascota, veterinario, fecha);
		Cita paraCancelar = Cita.programar(mascota, veterinario, fecha.plusHours(1));
		when(citaRepository.findById(10L)).thenReturn(Optional.of(paraCompletar));
		when(citaRepository.findById(11L)).thenReturn(Optional.of(paraCancelar));
		when(citaRepository.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));

		assertEquals(EstadoCita.COMPLETADA, service.completar(10L).getEstado());
		assertEquals(EstadoCita.CANCELADA, service.cancelar(11L).getEstado());
	}

	@Test
	@DisplayName("Error: buscar una cita inexistente")
	void citaNoExiste() {
		when(citaRepository.findById(404L)).thenReturn(Optional.empty());
		assertThrows(RecursoNoEncontradoException.class, () -> service.buscar(404L));
	}
}
