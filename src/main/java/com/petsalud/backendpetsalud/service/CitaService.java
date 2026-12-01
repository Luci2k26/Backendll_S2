package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.model.Cita;
import com.petsalud.backendpetsalud.model.EstadoCita;
import com.petsalud.backendpetsalud.model.Mascota;
import com.petsalud.backendpetsalud.model.Usuario;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class CitaService {

	private final CitaRepository citaRepository;
	private final MascotaRepository mascotaRepository;
	private final UsuarioRepository usuarioRepository;

	public CitaService(CitaRepository citaRepository, MascotaRepository mascotaRepository,
			UsuarioRepository usuarioRepository) {
		this.citaRepository = citaRepository;
		this.mascotaRepository = mascotaRepository;
		this.usuarioRepository = usuarioRepository;
	}

	@Transactional
	public Cita agendar(Long mascotaId, Long veterinarioId, LocalDateTime fechaHora) {
		Mascota mascota = mascotaRepository.findById(mascotaId)
				.orElseThrow(() -> new RecursoNoEncontradoException("Mascota", mascotaId));
		Usuario veterinario = usuarioRepository.findById(veterinarioId)
				.orElseThrow(() -> new RecursoNoEncontradoException("Veterinario", veterinarioId));
		if (citaRepository.existsByVeterinarioIdAndFechaHoraAndEstado(veterinarioId, fechaHora,
				EstadoCita.AGENDADA)) {
			throw new IllegalStateException("El veterinario ya tiene una cita agendada en ese horario");
		}
		return citaRepository.save(Cita.programar(mascota, veterinario, fechaHora));
	}

	@Transactional
	public Cita completar(Long id) {
		Cita cita = buscar(id);
		cita.completar();
		return citaRepository.save(cita);
	}

	@Transactional
	public Cita cancelar(Long id) {
		Cita cita = buscar(id);
		cita.cancelar();
		return citaRepository.save(cita);
	}

	@Transactional(readOnly = true)
	public Cita buscar(Long id) {
		return citaRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Cita", id));
	}
}
