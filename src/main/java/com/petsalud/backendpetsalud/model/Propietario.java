package com.petsalud.backendpetsalud.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Dueño de una o más mascotas. Acumula puntos del programa de recompensas. */
@Entity
@Table(name = "propietarios")
@Getter
@NoArgsConstructor
public class Propietario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Setter
	private Long id;

	@Column(nullable = false)
	private String nombre;

	private String email;

	private int puntos;

	@OneToMany(mappedBy = "propietario")
	private List<Mascota> mascotas = new ArrayList<>();

	public Propietario(String nombre, String email) {
		if (nombre == null || nombre.isBlank()) {
			throw new IllegalArgumentException("El nombre del propietario es obligatorio");
		}
		this.nombre = nombre;
		this.email = email;
	}

	public List<Mascota> getMascotas() {
		return Collections.unmodifiableList(mascotas);
	}

	/** Asigna una mascota a este propietario (mantiene ambos lados de la relación). */
	public void agregarMascota(Mascota mascota) {
		Objects.requireNonNull(mascota, "La mascota no puede ser nula");
		mascota.asignarPropietario(this);
	}

	List<Mascota> mascotasInternas() {
		return mascotas;
	}

	public void acumularPuntos(int cantidad) {
		if (cantidad < 0) {
			throw new IllegalArgumentException("Los puntos a acumular no pueden ser negativos");
		}
		this.puntos += cantidad;
	}

	public void canjearPuntos(int cantidad) {
		if (cantidad <= 0) {
			throw new IllegalArgumentException("Los puntos a canjear deben ser mayores a cero");
		}
		if (cantidad > puntos) {
			throw new IllegalStateException("Puntos insuficientes para el canje");
		}
		this.puntos -= cantidad;
	}
}
