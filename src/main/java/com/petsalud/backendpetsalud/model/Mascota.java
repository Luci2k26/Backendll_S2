package com.petsalud.backendpetsalud.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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

/** Mascota atendida en la clínica. Se vincula a un propietario, citas y un expediente médico. */
@Entity
@Table(name = "mascotas")
@Getter
@NoArgsConstructor
public class Mascota {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Setter
	private Long id;

	@Column(nullable = false)
	private String nombre;

	@Column(nullable = false)
	private String especie;

	private String raza;

	private int edad;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "propietario_id")
	private Propietario propietario;

	@OneToMany(mappedBy = "mascota")
	private List<Cita> citas = new ArrayList<>();

	@OneToOne(mappedBy = "mascota", fetch = FetchType.LAZY)
	private ExpedienteMedico expediente;

	public Mascota(String nombre, String especie, String raza, int edad) {
		if (nombre == null || nombre.isBlank()) {
			throw new IllegalArgumentException("El nombre de la mascota es obligatorio");
		}
		if (especie == null || especie.isBlank()) {
			throw new IllegalArgumentException("La especie de la mascota es obligatoria");
		}
		if (edad < 0) {
			throw new IllegalArgumentException("La edad no puede ser negativa");
		}
		this.nombre = nombre;
		this.especie = especie;
		this.raza = raza;
		this.edad = edad;
	}

	public List<Cita> getCitas() {
		return Collections.unmodifiableList(citas);
	}

	/** Asigna (o reasigna) el propietario manteniendo la consistencia de ambos lados. */
	public void asignarPropietario(Propietario nuevo) {
		Objects.requireNonNull(nuevo, "El propietario no puede ser nulo");
		if (this.propietario == nuevo) {
			return;
		}
		if (this.propietario != null) {
			this.propietario.mascotasInternas().remove(this);
		}
		this.propietario = nuevo;
		nuevo.mascotasInternas().add(this);
	}

	/** Registra una cita; la cita debe pertenecer a esta mascota. */
	public void registrarCita(Cita cita) {
		Objects.requireNonNull(cita, "La cita no puede ser nula");
		if (cita.getMascota() != this) {
			throw new IllegalArgumentException("La cita pertenece a otra mascota");
		}
		if (!citas.contains(cita)) {
			citas.add(cita);
		}
	}

	/** Crea el expediente médico de la mascota si aún no existe. */
	public ExpedienteMedico crearExpediente() {
		if (expediente == null) {
			expediente = new ExpedienteMedico(this);
		}
		return expediente;
	}

	public boolean tieneCitaAgendada() {
		return citas.stream().anyMatch(c -> c.getEstado() == EstadoCita.AGENDADA);
	}
}
