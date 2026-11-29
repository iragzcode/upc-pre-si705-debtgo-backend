package com.empresa.infrastructure.repositories;

import com.empresa.domain.model.Catalogo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CatalogoRepository extends JpaRepository<Catalogo, Integer> {

    List<Catalogo> findByEstadoIgnoreCase(String estado);
}
