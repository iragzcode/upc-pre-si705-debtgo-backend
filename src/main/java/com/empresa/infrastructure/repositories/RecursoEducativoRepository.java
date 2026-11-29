package com.empresa.infrastructure.repositories;

import com.empresa.domain.model.RecursoEducativo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecursoEducativoRepository extends JpaRepository<RecursoEducativo, Integer> {

    @EntityGraph(attributePaths = {"dataCatalogo"})
    @Query("SELECT r FROM RecursoEducativo r WHERE LOWER(r.estado) = 'activo' "
            + "AND (:idDataCatalogo IS NULL OR r.dataCatalogo.idDataCatalogo = :idDataCatalogo) "
            + "ORDER BY r.idRecurso DESC")
    List<RecursoEducativo> findActivosWithFilters(@Param("idDataCatalogo") Integer idDataCatalogo);
}
