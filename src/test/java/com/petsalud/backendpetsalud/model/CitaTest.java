package com.petsalud.backendpetsalud.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Entidad Cita")
class CitaTest {

	private Mascota mascota;
	private Usuario veterinario;
	private LocalDateTime futura;

	@BeforeEach
	void setUp() {
		mascota = new Mascota("Firulais", "Perro", "Labrador", 4);
		veterinario = new Usuario("vet", "x", "Dra. Vet", Rol.VETERINARIO);
		futura = LocalDateTime.now().plusDays(2);
	}

	@Test
	@DisplayName("Programar una cita válida la deja AGENDADA y enlazada con mascota y veterinario")
	void programarCitaValida() {
		Cita cita = Cita.programar(mascota, veterinario, futura);

		assertEquals(EstadoCita.AGENDADA, cita.getEstado());
		assertSame(mascota, cita.getMascota());
		assertSame(veterinario, cita.getVeterinario());
		assertEquals(futura, cita.getFechaHora());
		assertTrue(mascota.getCitas().contains(cita));
	}

	@Test
	@DisplayName("Error: la mascota es obligatoria")
	void mascotaNula() {
		assertThrows(IllegalArgumentException.class, () -> Cita.programar(null, veterinario, futura));
	}

	@Test
	@DisplayName("Error: el responsable debe tener rol VETERINARIO")
	void soloVeterinarioPuedeAtender() {
		Usuario cliente = new Usuario("cli", "x", "Cliente", Rol.CLIENTE);
		assertThrows(IllegalArgumentException.class, () -> Cita.programar(mascota, cliente, futura));
		assertThrows(IllegalArgumentException.class, () -> Cita.programar(mascota, null, futura));
	}

	@Test
	@DisplayName("Caso límite: fecha nula, pasada o igual a 'ahora' es rechazada")
	void fechaInvalida() {
		assertThrows(IllegalArgumentException.class, () -> Cita.programar(mascota, veterinario, null));
		assertThrows(IllegalArgumentException.class,
				() -> Cita.programar(mascota, veterinario, LocalDateTime.now().minusMinutes(1)));
		assertThrows(IllegalArgumentException.class,
				() -> Cita.programar(mascota, veterinario, LocalDateTime.now().minusSeconds(1)));
	}

	@Test
	@DisplayName("Una cita AGENDADA puede completarse")
	void completarCita() {
		Cita cita = Cita.programar(mascota, veterinario, futura);
		cita.completar();
		assertEquals(EstadoCita.COMPLETADA, cita.getEstado());
	}

	@Test
	@DisplayName("Una cita AGENDADA puede cancelarse")
	void cancelarCita() {
		Cita cita = Cita.programar(mascota, veterinario, futura);
		cita.cancelar();
		assertEquals(EstadoCita.CANCELADA, cita.getEstado());
	}

	@Test
	@DisplayName("Error: no se puede cancelar una cita ya completada ni completar una cancelada")
	void transicionesInvalidas() {
		Cita completada = Cita.programar(mascota, veterinario, futura);
		completada.completar();
		assertThrows(IllegalStateException.class, completada::cancelar);
		assertThrows(IllegalStateException.class, completada::completar);

		Cita cancelada = Cita.programar(mascota, veterinario, futura.plusHours(1));
		cancelada.cancelar();
		assertThrows(IllegalStateException.class, cancelada::completar);
		assertThrows(IllegalStateException.class, () -> cancelada.reprogramar(futura.plusDays(3)));
	}

	@Test
	@DisplayName("Reprogramar cambia la fecha si la cita está AGENDADA y la nueva fecha es futura")
	void reprogramarCita() {
		Cita cita = Cita.programar(mascota, veterinario, futura);
		LocalDateTime nueva = futura.plusDays(5);

		cita.reprogramar(nueva);

		assertEquals(nueva, cita.getFechaHora());
		assertEquals(EstadoCita.AGENDADA, cita.getEstado());
		assertThrows(IllegalArgumentException.class, () -> cita.reprogramar(LocalDateTime.now().minusDays(1)));
	}
}
