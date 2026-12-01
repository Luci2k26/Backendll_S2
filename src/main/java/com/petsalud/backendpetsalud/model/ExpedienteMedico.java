package com.petsalud.backendpetsalud.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Historial médico de una mascota. Solo veterinarios y administradores pueden consultarlo. */
@Entity
@Table(name = "expedientes_medicos")
@Getter
@NoArgsConstructor
public class ExpedienteMedico {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Setter
	private Long id;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "mascota_id", unique = true)
	private Mascota mascota;

	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinColumn(name = "expediente_id")
	private List<RegistroMedico> registros = new ArrayList<>();

	public ExpedienteMedico(Mascota mascota) {
		this.mascota = Objects.requireNonNull(mascota, "La mascota es obligatoria");
	}

	public List<RegistroMedico> getRegistros() {
		return Collections.unmodifiableList(registros);
	}

	/** Regla de acceso: solo VETERINARIO o ADMINISTRADOR. */
	public boolean puedeAcceder(Usuario usuario) {
		return usuario != null && (usuario.getRol() == Rol.VETERINARIO || usuario.getRol() == Rol.ADMINISTRADOR);
	}

	public RegistroMedico registrarConsulta(Usuario veterinario, String diagnostico, String tratamiento,
			String descripcion) {
		RegistroMedico registro = new RegistroMedico(veterinario, diagnostico, tratamiento, descripcion);
		registros.add(registro);
		return registro;
	}

	/** Devuelve el historial (solo lectura) si el solicitante tiene permiso. */
	public List<RegistroMedico> obtenerRegistros(Usuario solicitante) {
		if (!puedeAcceder(solicitante)) {
			throw new SecurityException("El usuario no tiene permiso para ver el expediente médico");
		}
		return Collections.unmodifiableList(registros);
	}

	public Optional<RegistroMedico> ultimoRegistro() {
		return registros.isEmpty() ? Optional.empty() : Optional.of(registros.get(registros.size() - 1));
	}
}
