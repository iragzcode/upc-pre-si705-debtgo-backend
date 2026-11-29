package com.empresa.infrastructure.repositories;

import com.empresa.domain.model.RolHasOpcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RolHasOpcionRepository extends JpaRepository<RolHasOpcion, Integer> {
}
