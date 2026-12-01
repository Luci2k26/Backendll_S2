package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.ItemVenta;
import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.exception.StockInsuficienteException;
import com.petsalud.backendpetsalud.model.CategoriaProducto;
import com.petsalud.backendpetsalud.model.Producto;
import com.petsalud.backendpetsalud.model.Propietario;
import com.petsalud.backendpetsalud.model.Venta;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import com.petsalud.backendpetsalud.repository.PropietarioRepository;
import com.petsalud.backendpetsalud.repository.VentaRepository;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("VentaService")
class VentaServiceTest {

	@Mock
	private VentaRepository ventaRepository;
	@Mock
	private ProductoRepository productoRepository;
	@Mock
	private PropietarioRepository propietarioRepository;
	@InjectMocks
	private VentaService service;

	private Propietario cliente;
	private Producto antiparasitario;

	@BeforeEach
	void setUp() {
		cliente = new Propietario("Ana Pérez", "ana@correo.cl");
		antiparasitario = new Producto("Antiparasitario", CategoriaProducto.MEDICAMENTOS, 12000, 10, 2);
	}

	@Test
	@DisplayName("Registra la venta, descuenta stock y acredita puntos")
	void registrarVentaExitosa() {
		when(propietarioRepository.findById(1L)).thenReturn(Optional.of(cliente));
		when(productoRepository.findById(5L)).thenReturn(Optional.of(antiparasitario));
		when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

		Venta venta = service.registrar(1L, List.of(new ItemVenta(5L, 2)));

		assertEquals(24000, venta.getTotal());
		assertTrue(venta.isConfirmada());
		assertEquals(8, antiparasitario.getStock());
		assertEquals(24, cliente.getPuntos());
		verify(ventaRepository).save(venta);
	}

	@Test
	@DisplayName("Error: stock insuficiente no guarda la venta")
	void stockInsuficiente() {
		when(propietarioRepository.findById(1L)).thenReturn(Optional.of(cliente));
		when(productoRepository.findById(5L)).thenReturn(Optional.of(antiparasitario));

		assertThrows(StockInsuficienteException.class, () -> service.registrar(1L, List.of(new ItemVenta(5L, 11))));
		verify(ventaRepository, never()).save(any(Venta.class));
		assertEquals(0, cliente.getPuntos());
	}

	@Test
	@DisplayName("Error: cliente o producto inexistentes")
	void recursosInexistentes() {
		when(propietarioRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(RecursoNoEncontradoException.class, () -> service.registrar(99L, List.of(new ItemVenta(5L, 1))));

		when(propietarioRepository.findById(1L)).thenReturn(Optional.of(cliente));
		when(productoRepository.findById(404L)).thenReturn(Optional.empty());
		assertThrows(RecursoNoEncontradoException.class, () -> service.registrar(1L, List.of(new ItemVenta(404L, 1))));
	}

	@Test
	@DisplayName("Caso límite: lista de productos nula o vacía")
	void ventaSinItems() {
		assertThrows(IllegalArgumentException.class, () -> service.registrar(1L, List.of()));
		assertThrows(IllegalArgumentException.class, () -> service.registrar(1L, null));
	}
}
