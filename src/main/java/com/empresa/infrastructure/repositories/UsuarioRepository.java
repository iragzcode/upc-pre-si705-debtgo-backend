package com.empresa.infrastructure.repositories;

import com.empresa.domain.model.Usuario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    @EntityGraph(attributePaths = {"roles", "roles.opciones", "ubigeo"})
    Optional<Usuario> findByLogin(String login);

    boolean existsByLoginIgnoreCase(String login);

    boolean existsByDni(String dni);

    boolean existsByCorreoIgnoreCase(String correo);
}
