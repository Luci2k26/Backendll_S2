package com.petsalud.backendpetsalud.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Transacción de venta asociada a un cliente y a los productos adquiridos. */
@Entity
@Table(name = "ventas")
@Getter
@NoArgsConstructor
public class Venta {

	/** Regla del programa de recompensas: 1 punto por cada $1.000 de compra. */
	public static final int MONTO_POR_PUNTO = 1000;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Setter
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "cliente_id")
	private Propietario cliente;

	private LocalDateTime fecha;

	private boolean confirmada;

	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinColumn(name = "venta_id")
	private List<DetalleVenta> detalles = new ArrayList<>();

	public Venta(Propietario cliente) {
		this.cliente = Objects.requireNonNull(cliente, "La venta debe asociarse a un cliente");
		this.fecha = LocalDateTime.now();
	}

	public List<DetalleVenta> getDetalles() {
		return Collections.unmodifiableList(detalles);
	}

	/** Agrega un producto a la venta y descuenta el stock disponible. */
	public void agregarProducto(Producto producto, int cantidad) {
		if (confirmada) {
			throw new IllegalStateException("No se pueden agregar productos a una venta confirmada");
		}
		Objects.requireNonNull(producto, "El producto es obligatorio");
		producto.descontarStock(cantidad);
		detalles.add(new DetalleVenta(producto, cantidad));
	}

	public int getTotal() {
		return detalles.stream().mapToInt(DetalleVenta::subtotal).sum();
	}

	public int puntosGenerados() {
		return getTotal() / MONTO_POR_PUNTO;
	}

	/** Confirma la venta y acredita los puntos de recompensa al cliente. */
	public void confirmar() {
		if (confirmada) {
			throw new IllegalStateException("La venta ya fue confirmada");
		}
		if (detalles.isEmpty()) {
			throw new IllegalStateException("No se puede confirmar una venta sin productos");
		}
		cliente.acumularPuntos(puntosGenerados());
		confirmada = true;
	}
}
