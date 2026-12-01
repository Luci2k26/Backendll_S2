package com.petsalud.backendpetsalud.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Entidades Mascota y Propietario")
class MascotaTest {

	private Propietario ana;
	private Mascota firulais;

	@BeforeEach
	void setUp() {
		ana = new Propietario("Ana Pérez", "ana@correo.cl");
		firulais = new Mascota("Firulais", "Perro", "Labrador", 4);
	}

	@Test
	@DisplayName("Crea el perfil completo de la mascota")
	void perfilCompleto() {
		assertEquals("Firulais", firulais.getNombre());
		assertEquals("Perro", firulais.getEspecie());
		assertEquals("Labrador", firulais.getRaza());
		assertEquals(4, firulais.getEdad());
	}

	@Test
	@DisplayName("Error: nombre y especie obligatorios")
	void camposObligatorios() {
		assertThrows(IllegalArgumentException.class, () -> new Mascota(null, "Perro", "x", 1));
		assertThrows(IllegalArgumentException.class, () -> new Mascota("  ", "Perro", "x", 1));
		assertThrows(IllegalArgumentException.class, () -> new Mascota("Luna", null, "x", 1));
		assertThrows(IllegalArgumentException.class, () -> new Mascota("Luna", " ", "x", 1));
	}

	@ParameterizedTest(name = "edad {0} es inválida")
	@ValueSource(ints = { -1, -10 })
	@DisplayName("Caso límite: edad negativa es rechazada")
	void edadNegativa(int edad) {
		assertThrows(IllegalArgumentException.class, () -> new Mascota("Luna", "Gato", "Siamés", edad));
	}

	@Test
	@DisplayName("Caso límite: edad 0 (cachorro recién nacido) es válida")
	void edadCeroValida() {
		assertEquals(0, new Mascota("Cachorro", "Perro", "Mestizo", 0).getEdad());
	}

	@Test
	@DisplayName("Asignar propietario mantiene ambos lados de la relación")
	void asignarPropietario() {
		firulais.asignarPropietario(ana);

		assertSame(ana, firulais.getPropietario());
		assertTrue(ana.getMascotas().contains(firulais));
	}

	@Test
	@DisplayName("Un propietario puede tener múltiples mascotas")
	void multiplesMascotas() {
		Mascota luna = new Mascota("Luna", "Gato", "Siamés", 2);
		ana.agregarMascota(firulais);
		ana.agregarMascota(luna);

		assertEquals(2, ana.getMascotas().size());
	}

	@Test
	@DisplayName("Reasignar la mascota la quita del propietario anterior")
	void reasignarPropietario() {
		Propietario luis = new Propietario("Luis Soto", "luis@correo.cl");
		ana.agregarMascota(firulais);

		luis.agregarMascota(firulais);

		assertFalse(ana.getMascotas().contains(firulais));
		assertTrue(luis.getMascotas().contains(firulais));
		assertSame(luis, firulais.getPropietario());
	}

	@Test
	@DisplayName("Caso límite: asignar el mismo propietario dos veces no duplica la mascota")
	void asignacionIdempotente() {
		ana.agregarMascota(firulais);
		ana.agregarMascota(firulais);
		assertEquals(1, ana.getMascotas().size());
	}

	@Test
	@DisplayName("Error: propietario o mascota nulos")
	void nulos() {
		assertThrows(NullPointerException.class, () -> firulais.asignarPropietario(null));
		assertThrows(NullPointerException.class, () -> ana.agregarMascota(null));
	}

	@Test
	@DisplayName("La lista de mascotas del propietario es de solo lectura")
	void listaInmodificable() {
		assertThrows(UnsupportedOperationException.class, () -> ana.getMascotas().add(firulais));
	}

	@Test
	@DisplayName("Consistencia con citas: solo registra citas propias y detecta citas agendadas")
	void consistenciaConCitas() {
		Usuario vet = new Usuario("vet", "x", "Dra. Vet", Rol.VETERINARIO);
		Cita cita = Cita.programar(firulais, vet, LocalDateTime.now().plusDays(1));

		assertTrue(firulais.tieneCitaAgendada());
		cita.cancelar();
		assertFalse(firulais.tieneCitaAgendada());

		Mascota otra = new Mascota("Luna", "Gato", "Siamés", 2);
		assertThrows(IllegalArgumentException.class, () -> otra.registrarCita(cita));
		assertThrows(NullPointerException.class, () -> otra.registrarCita(null));
	}

	@Test
	@DisplayName("Consistencia con fichas: el expediente se crea una sola vez y apunta a la mascota")
	void consistenciaConExpediente() {
		ExpedienteMedico exp = firulais.crearExpediente();

		assertNotNull(exp);
		assertSame(firulais, exp.getMascota());
		assertSame(exp, firulais.crearExpediente());
	}

	@Test
	@DisplayName("Propietario: acumular y canjear puntos con sus límites")
	void puntosDelPropietario() {
		ana.acumularPuntos(10);
		ana.canjearPuntos(4);
		assertEquals(6, ana.getPuntos());

		assertThrows(IllegalStateException.class, () -> ana.canjearPuntos(7));
		assertThrows(IllegalArgumentException.class, () -> ana.canjearPuntos(0));
		assertThrows(IllegalArgumentException.class, () -> ana.acumularPuntos(-1));
		assertThrows(IllegalArgumentException.class, () -> new Propietario(" ", "x@x.cl"));
	}
}
