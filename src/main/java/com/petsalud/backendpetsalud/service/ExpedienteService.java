package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.ConsultaRequest;
import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.model.ExpedienteMedico;
import com.petsalud.backendpetsalud.model.Mascota;
import com.petsalud.backendpetsalud.model.RegistroMedico;
import com.petsalud.backendpetsalud.model.Usuario;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExpedienteService {

	private final ExpedienteMedicoRepository expedienteRepository;
	private final MascotaRepository mascotaRepository;
	private final UsuarioRepository usuarioRepository;

	public ExpedienteService(ExpedienteMedicoRepository expedienteRepository, MascotaRepository mascotaRepository,
			UsuarioRepository usuarioRepository) {
		this.expedienteRepository = expedienteRepository;
		this.mascotaRepository = mascotaRepository;
		this.usuarioRepository = usuarioRepository;
	}

	@Transactional(readOnly = true)
	public List<RegistroMedico> obtenerRegistros(Long mascotaId, String username) {
		Usuario solicitante = buscarUsuario(username);
		ExpedienteMedico expediente = expedienteRepository.findByMascotaId(mascotaId)
				.orElseThrow(() -> new RecursoNoEncontradoException("Expediente de mascota", mascotaId));
		// copia dentro de la transacción: evita LazyInitializationException al serializar la respuesta
		return List.copyOf(expediente.obtenerRegistros(solicitante));
	}

	@Transactional
	public RegistroMedico registrarConsulta(Long mascotaId, String username, ConsultaRequest consulta) {
		Usuario veterinario = buscarUsuario(username);
		ExpedienteMedico expediente = expedienteRepository.findByMascotaId(mascotaId)
				.orElseGet(() -> crearExpediente(mascotaId));
		RegistroMedico registro = expediente.registrarConsulta(veterinario, consulta.diagnostico(),
				consulta.tratamiento(), consulta.descripcion());
		expedienteRepository.save(expediente);
		return registro;
	}

	private ExpedienteMedico crearExpediente(Long mascotaId) {
		Mascota mascota = mascotaRepository.findById(mascotaId)
				.orElseThrow(() -> new RecursoNoEncontradoException("Mascota", mascotaId));
		return new ExpedienteMedico(mascota);
	}

	private Usuario buscarUsuario(String username) {
		return usuarioRepository.findByUsername(username)
				.orElseThrow(() -> new SecurityException("Usuario no registrado: " + username));
	}
}
