package com.petsalud.backendpetsalud.model;

import com.petsalud.backendpetsalud.exception.StockInsuficienteException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Entidades Venta y Producto")
class VentaTest {

	private Propietario cliente;
	private Producto antiparasitario;
	private Producto correa;

	@BeforeEach
	void setUp() {
		cliente = new Propietario("Ana Pérez", "ana@correo.cl");
		antiparasitario = new Producto("Antiparasitario", CategoriaProducto.MEDICAMENTOS, 12000, 20, 5);
		correa = new Producto("Correa", CategoriaProducto.ACCESORIOS, 8000, 3, 2);
	}

	@Test
	@DisplayName("La venta queda asociada al cliente y vinculada a los productos")
	void ventaVinculada() {
		Venta venta = new Venta(cliente);
		venta.agregarProducto(antiparasitario, 2);

		assertSame(cliente, venta.getCliente());
		assertEquals(1, venta.getDetalles().size());
		assertSame(antiparasitario, venta.getDetalles().get(0).getProducto());
		assertEquals(2, venta.getDetalles().get(0).getCantidad());
	}

	@Test
	@DisplayName("Calcula el total sumando los subtotales de cada línea")
	void calculaTotal() {
		Venta venta = new Venta(cliente);
		venta.agregarProducto(antiparasitario, 2); // 24.000
		venta.agregarProducto(correa, 1); // 8.000

		assertEquals(32000, venta.getTotal());
	}

	@Test
	@DisplayName("Control de stock: agregar un producto descuenta el inventario")
	void descuentaStock() {
		new Venta(cliente).agregarProducto(antiparasitario, 4);
		assertEquals(16, antiparasitario.getStock());
	}

	@Test
	@DisplayName("Error: stock insuficiente lanza excepción y no modifica el inventario ni la venta")
	void stockInsuficiente() {
		Venta venta = new Venta(cliente);

		assertThrows(StockInsuficienteException.class, () -> venta.agregarProducto(correa, 4));

		assertEquals(3, correa.getStock());
		assertTrue(venta.getDetalles().isEmpty());
	}

	@Test
	@DisplayName("Caso límite: se puede comprar exactamente todo el stock disponible")
	void comprarTodoElStock() {
		new Venta(cliente).agregarProducto(correa, 3);
		assertEquals(0, correa.getStock());
		assertTrue(correa.necesitaReabastecimiento());
	}

	@ParameterizedTest(name = "cantidad {0} es inválida")
	@CsvSource({ "0", "-1", "-100" })
	@DisplayName("Caso límite: cantidades cero o negativas son rechazadas")
	void cantidadInvalida(int cantidad) {
		Venta venta = new Venta(cliente);
		assertThrows(IllegalArgumentException.class, () -> venta.agregarProducto(antiparasitario, cantidad));
		assertEquals(20, antiparasitario.getStock());
	}

	@Test
	@DisplayName("Alerta de reabastecimiento cuando el stock llega al mínimo")
	void alertaReabastecimiento() {
		assertFalse(antiparasitario.necesitaReabastecimiento());
		antiparasitario.descontarStock(15); // queda en 5 = mínimo
		assertTrue(antiparasitario.necesitaReabastecimiento());
		antiparasitario.reponerStock(10);
		assertFalse(antiparasitario.necesitaReabastecimiento());
		assertThrows(IllegalArgumentException.class, () -> antiparasitario.reponerStock(0));
	}

	@ParameterizedTest(name = "total {0} genera {1} puntos")
	@CsvSource({ "999, 0", "1000, 1", "1999, 1", "24000, 24" })
	@DisplayName("Recompensas: 1 punto por cada $1.000 (valores límite)")
	void puntosPorCompra(int monto, int puntos) {
		Producto p = new Producto("Genérico", CategoriaProducto.ALIMENTOS, monto, 1, 0);
		Venta venta = new Venta(cliente);
		venta.agregarProducto(p, 1);
		assertEquals(puntos, venta.puntosGenerados());
	}

	@Test
	@DisplayName("Confirmar acredita puntos al cliente y bloquea nuevas modificaciones")
	void confirmarVenta() {
		Venta venta = new Venta(cliente);
		venta.agregarProducto(antiparasitario, 2); // 24.000 => 24 puntos

		venta.confirmar();

		assertTrue(venta.isConfirmada());
		assertEquals(24, cliente.getPuntos());
		assertThrows(IllegalStateException.class, venta::confirmar);
		assertThrows(IllegalStateException.class, () -> venta.agregarProducto(correa, 1));
	}

	@Test
	@DisplayName("Error: no se confirma una venta vacía; la venta exige cliente")
	void ventaInvalida() {
		assertThrows(IllegalStateException.class, () -> new Venta(cliente).confirmar());
		assertThrows(NullPointerException.class, () -> new Venta(null));
		assertThrows(NullPointerException.class, () -> new Venta(cliente).agregarProducto(null, 1));
	}

	@Test
	@DisplayName("Producto: validaciones de creación")
	void validacionesProducto() {
		assertThrows(IllegalArgumentException.class, () -> new Producto(" ", CategoriaProducto.ALIMENTOS, 1, 1, 1));
		assertThrows(IllegalArgumentException.class, () -> new Producto("x", null, 1, 1, 1));
		assertThrows(IllegalArgumentException.class, () -> new Producto("x", CategoriaProducto.ALIMENTOS, 0, 1, 1));
		assertThrows(IllegalArgumentException.class, () -> new Producto("x", CategoriaProducto.ALIMENTOS, 1, -1, 1));
	}
}
