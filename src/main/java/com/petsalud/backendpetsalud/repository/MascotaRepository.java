package com.petsalud.backendpetsalud.repository;

import com.petsalud.backendpetsalud.model.Mascota;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MascotaRepository extends JpaRepository<Mascota, Long> {
}
