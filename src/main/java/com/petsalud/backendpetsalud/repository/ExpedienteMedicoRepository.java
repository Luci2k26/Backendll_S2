package com.petsalud.backendpetsalud.repository;

import com.petsalud.backendpetsalud.model.ExpedienteMedico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExpedienteMedicoRepository extends JpaRepository<ExpedienteMedico, Long> {

	Optional<ExpedienteMedico> findByMascotaId(Long mascotaId);
}
