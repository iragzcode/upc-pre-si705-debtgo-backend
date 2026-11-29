package com.empresa.infrastructure.repositories;

import com.empresa.domain.model.UsuarioHasRol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioHasRolRepository extends JpaRepository<UsuarioHasRol, Integer> {
}
