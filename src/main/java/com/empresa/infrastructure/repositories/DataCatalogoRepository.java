package com.empresa.infrastructure.repositories;

import com.empresa.domain.model.DataCatalogo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DataCatalogoRepository extends JpaRepository<DataCatalogo, Integer> {

    @Query("SELECT d FROM DataCatalogo d WHERE d.catalogo.idCatalogo = :idCatalogo AND LOWER(d.estado) = 'activo'")
    List<DataCatalogo> findActivosByCatalogoId(@Param("idCatalogo") Integer idCatalogo);
}
