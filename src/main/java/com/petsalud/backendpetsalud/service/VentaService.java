package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.ItemVenta;
import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.model.Producto;
import com.petsalud.backendpetsalud.model.Propietario;
import com.petsalud.backendpetsalud.model.Venta;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import com.petsalud.backendpetsalud.repository.PropietarioRepository;
import com.petsalud.backendpetsalud.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VentaService {

	private final VentaRepository ventaRepository;
	private final ProductoRepository productoRepository;
	private final PropietarioRepository propietarioRepository;

	public VentaService(VentaRepository ventaRepository, ProductoRepository productoRepository,
			PropietarioRepository propietarioRepository) {
		this.ventaRepository = ventaRepository;
		this.productoRepository = productoRepository;
		this.propietarioRepository = propietarioRepository;
	}

	/**
	 * Registra una venta de forma atómica: si algún producto no tiene stock, la transacción
	 * completa se revierte y no se descuenta inventario de ningún producto.
	 */
	@Transactional
	public Venta registrar(Long clienteId, List<ItemVenta> items) {
		if (items == null || items.isEmpty()) {
			throw new IllegalArgumentException("La venta debe incluir al menos un producto");
		}
		Propietario cliente = propietarioRepository.findById(clienteId)
				.orElseThrow(() -> new RecursoNoEncontradoException("Cliente", clienteId));
		Venta venta = new Venta(cliente);
		for (ItemVenta item : items) {
			Producto producto = productoRepository.findById(item.productoId())
					.orElseThrow(() -> new RecursoNoEncontradoException("Producto", item.productoId()));
			venta.agregarProducto(producto, item.cantidad());
		}
		venta.confirmar();
		return ventaRepository.save(venta);
	}
}
