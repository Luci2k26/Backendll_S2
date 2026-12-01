package com.petsalud.backendpetsalud.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Cita veterinaria: une una mascota con un veterinario en una fecha y hora. */
@Entity
@Table(name = "citas")
@Getter
@NoArgsConstructor
public class Cita {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Setter
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "mascota_id")
	private Mascota mascota;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "veterinario_id")
	private Usuario veterinario;

	@Column(nullable = false)
	private LocalDateTime fechaHora;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private EstadoCita estado;

	private Cita(Mascota mascota, Usuario veterinario, LocalDateTime fechaHora) {
		this.mascota = mascota;
		this.veterinario = veterinario;
		this.fechaHora = fechaHora;
		this.estado = EstadoCita.AGENDADA;
	}

	/** Programa una cita nueva en estado AGENDADA y la enlaza con la mascota. */
	public static Cita programar(Mascota mascota, Usuario veterinario, LocalDateTime fechaHora) {
		if (mascota == null) {
			throw new IllegalArgumentException("La mascota es obligatoria");
		}
		if (veterinario == null || veterinario.getRol() != Rol.VETERINARIO) {
			throw new IllegalArgumentException("La cita debe asignarse a un usuario con rol VETERINARIO");
		}
		validarFechaFutura(fechaHora);
		Cita cita = new Cita(mascota, veterinario, fechaHora);
		mascota.registrarCita(cita);
		return cita;
	}

	public void completar() {
		exigirAgendada("completar");
		this.estado = EstadoCita.COMPLETADA;
	}

	public void cancelar() {
		exigirAgendada("cancelar");
		this.estado = EstadoCita.CANCELADA;
	}

	public void reprogramar(LocalDateTime nuevaFecha) {
		exigirAgendada("reprogramar");
		validarFechaFutura(nuevaFecha);
		this.fechaHora = nuevaFecha;
	}

	private void exigirAgendada(String accion) {
		if (estado != EstadoCita.AGENDADA) {
			throw new IllegalStateException("No se puede " + accion + " una cita en estado " + estado);
		}
	}

	private static void validarFechaFutura(LocalDateTime fecha) {
		if (fecha == null || !fecha.isAfter(LocalDateTime.now())) {
			throw new IllegalArgumentException("La fecha de la cita debe ser futura");
		}
	}
}
