package com.petsalud.backendpetsalud.model;

import com.petsalud.backendpetsalud.exception.StockInsuficienteException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Producto del inventario. El precio se maneja en pesos chilenos (enteros). */
@Entity
@Table(name = "productos")
@Getter
@NoArgsConstructor
public class Producto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Setter
	private Long id;

	@Column(nullable = false)
	private String nombre;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private CategoriaProducto categoria;

	private int precio;

	private int stock;

	private int stockMinimo;

	public Producto(String nombre, CategoriaProducto categoria, int precio, int stock, int stockMinimo) {
		if (nombre == null || nombre.isBlank()) {
			throw new IllegalArgumentException("El nombre del producto es obligatorio");
		}
		if (categoria == null) {
			throw new IllegalArgumentException("La categoría es obligatoria");
		}
		if (precio <= 0) {
			throw new IllegalArgumentException("El precio debe ser mayor a cero");
		}
		if (stock < 0 || stockMinimo < 0) {
			throw new IllegalArgumentException("El stock no puede ser negativo");
		}
		this.nombre = nombre;
		this.categoria = categoria;
		this.precio = precio;
		this.stock = stock;
		this.stockMinimo = stockMinimo;
	}

	public void descontarStock(int cantidad) {
		if (cantidad <= 0) {
			throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
		}
		if (cantidad > stock) {
			throw new StockInsuficienteException(nombre, stock, cantidad);
		}
		this.stock -= cantidad;
	}

	public void reponerStock(int cantidad) {
		if (cantidad <= 0) {
			throw new IllegalArgumentException("La cantidad a reponer debe ser mayor a cero");
		}
		this.stock += cantidad;
	}

	/** Alerta de reabastecimiento cuando el stock llega al mínimo configurado. */
	public boolean necesitaReabastecimiento() {
		return stock <= stockMinimo;
	}
}
