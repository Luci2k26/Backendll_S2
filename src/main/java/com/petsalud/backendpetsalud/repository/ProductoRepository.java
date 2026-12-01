package com.petsalud.backendpetsalud.repository;

import com.petsalud.backendpetsalud.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
}
