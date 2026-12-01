package com.petsalud.backendpetsalud.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Entidad ExpedienteMedico")
class ExpedienteMedicoTest {

	private ExpedienteMedico expediente;
	private Usuario veterinario;
	private Usuario cliente;
	private Usuario admin;

	@BeforeEach
	void setUp() {
		expediente = new ExpedienteMedico(new Mascota("Firulais", "Perro", "Labrador", 4));
		veterinario = new Usuario("vet", "x", "Dra. Vet", Rol.VETERINARIO);
		cliente = new Usuario("cli", "x", "Cliente", Rol.CLIENTE);
		admin = new Usuario("admin", "x", "Admin", Rol.ADMINISTRADOR);
	}

	@Test
	@DisplayName("Registra una consulta completa con diagnóstico, tratamiento y descripción")
	void registroCompleto() {
		RegistroMedico r = expediente.registrarConsulta(veterinario, "Otitis", "Gotas óticas", "Revisión de oído");

		assertEquals("Otitis", r.getDiagnostico());
		assertEquals("Gotas óticas", r.getTratamiento());
		assertEquals("Revisión de oído", r.getDescripcion());
		assertSame(veterinario, r.getVeterinario());
		assertEquals(1, expediente.getRegistros().size());
	}

	@Test
	@DisplayName("Error: diagnóstico y tratamiento no pueden ser vacíos")
	void registroIncompleto() {
		assertThrows(IllegalArgumentException.class, () -> expediente.registrarConsulta(veterinario, null, "t", "d"));
		assertThrows(IllegalArgumentException.class, () -> expediente.registrarConsulta(veterinario, " ", "t", "d"));
		assertThrows(IllegalArgumentException.class, () -> expediente.registrarConsulta(veterinario, "d", null, "d"));
		assertThrows(IllegalArgumentException.class, () -> expediente.registrarConsulta(veterinario, "d", "", "d"));
		assertTrue(expediente.getRegistros().isEmpty());
	}

	@Test
	@DisplayName("Error: solo un VETERINARIO puede registrar consultas")
	void soloVeterinarioRegistra() {
		assertThrows(IllegalArgumentException.class, () -> expediente.registrarConsulta(cliente, "d", "t", "x"));
		assertThrows(IllegalArgumentException.class, () -> expediente.registrarConsulta(admin, "d", "t", "x"));
		assertThrows(IllegalArgumentException.class, () -> expediente.registrarConsulta(null, "d", "t", "x"));
	}

	@Test
	@DisplayName("Accesibilidad: veterinario y administrador acceden; cliente y anónimo no")
	void accesibilidadPorRol() {
		assertTrue(expediente.puedeAcceder(veterinario));
		assertTrue(expediente.puedeAcceder(admin));
		assertFalse(expediente.puedeAcceder(cliente));
		assertFalse(expediente.puedeAcceder(null));
	}

	@ParameterizedTest
	@EnumSource(value = Rol.class, names = "CLIENTE")
	@DisplayName("Un rol sin permiso recibe SecurityException al leer el historial")
	void lecturaDenegada(Rol rol) {
		Usuario sinPermiso = new Usuario("u", "x", "U", rol);
		assertThrows(SecurityException.class, () -> expediente.obtenerRegistros(sinPermiso));
		assertThrows(SecurityException.class, () -> expediente.obtenerRegistros(null));
	}

	@Test
	@DisplayName("El veterinario lee el historial y este es de solo lectura")
	void lecturaPermitida() {
		expediente.registrarConsulta(veterinario, "Otitis", "Gotas", "x");
		var registros = expediente.obtenerRegistros(veterinario);

		assertEquals(1, registros.size());
		assertThrows(UnsupportedOperationException.class, () -> registros.clear());
		assertThrows(UnsupportedOperationException.class, () -> expediente.getRegistros().clear());
	}

	@Test
	@DisplayName("Caso límite: expediente vacío no tiene último registro; con datos devuelve el más reciente")
	void ultimoRegistro() {
		assertTrue(expediente.ultimoRegistro().isEmpty());

		expediente.registrarConsulta(veterinario, "Otitis", "Gotas", "x");
		expediente.registrarConsulta(veterinario, "Alergia", "Antihistamínico", "y");

		assertEquals("Alergia", expediente.ultimoRegistro().orElseThrow().getDiagnostico());
	}

	@Test
	@DisplayName("Error: el expediente exige una mascota")
	void mascotaObligatoria() {
		assertThrows(NullPointerException.class, () -> new ExpedienteMedico(null));
	}
}
