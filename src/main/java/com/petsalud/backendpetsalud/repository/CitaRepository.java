package com.petsalud.backendpetsalud.repository;

import com.petsalud.backendpetsalud.model.Cita;
import com.petsalud.backendpetsalud.model.EstadoCita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface CitaRepository extends JpaRepository<Cita, Long> {

	/** Permite detectar choques de horario de un veterinario. */
	boolean existsByVeterinarioIdAndFechaHoraAndEstado(Long veterinarioId, LocalDateTime fechaHora, EstadoCita estado);
}
