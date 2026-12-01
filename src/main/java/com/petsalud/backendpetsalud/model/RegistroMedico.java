package com.petsalud.backendpetsalud.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Entrada del historial clínico: diagnóstico, tratamiento y descripción de una consulta. */
@Entity
@Table(name = "registros_medicos")
@Getter
@NoArgsConstructor
public class RegistroMedico {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private LocalDateTime fecha;

	@Column(nullable = false)
	private String diagnostico;

	@Column(nullable = false)
	private String tratamiento;

	@Column(length = 1000)
	private String descripcion;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "veterinario_id")
	private Usuario veterinario;

	public RegistroMedico(Usuario veterinario, String diagnostico, String tratamiento, String descripcion) {
		if (veterinario == null || veterinario.getRol() != Rol.VETERINARIO) {
			throw new IllegalArgumentException("El registro debe ser creado por un VETERINARIO");
		}
		if (diagnostico == null || diagnostico.isBlank()) {
			throw new IllegalArgumentException("El diagnóstico es obligatorio");
		}
		if (tratamiento == null || tratamiento.isBlank()) {
			throw new IllegalArgumentException("El tratamiento es obligatorio");
		}
		this.veterinario = veterinario;
		this.diagnostico = diagnostico;
		this.tratamiento = tratamiento;
		this.descripcion = descripcion;
		this.fecha = LocalDateTime.now();
	}
}
