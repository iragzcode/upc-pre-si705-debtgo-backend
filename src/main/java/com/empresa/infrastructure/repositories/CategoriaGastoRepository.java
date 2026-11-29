package com.empresa.infrastructure.repositories;

import com.empresa.domain.model.CategoriaGasto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoriaGastoRepository extends JpaRepository<CategoriaGasto, Integer> {

    @Query("SELECT c FROM CategoriaGasto c WHERE c.usuario.idUsuario = :idUsuario "
            + "AND LOWER(c.estado) = 'activo' "
            + "AND (:periodo IS NULL OR c.periodo = :periodo) "
            + "ORDER BY c.periodo DESC, c.nombre ASC")
    List<CategoriaGasto> findActivasByUsuarioAndPeriodo(
            @Param("idUsuario") Integer idUsuario,
            @Param("periodo") String periodo
    );

    Optional<CategoriaGasto> findByIdCategoriaAndUsuario_IdUsuario(Integer idCategoria, Integer idUsuario);

    boolean existsByNombreIgnoreCaseAndPeriodoAndUsuario_IdUsuarioAndEstadoIgnoreCase(
            String nombre, String periodo, Integer idUsuario, String estado
    );

    boolean existsByNombreIgnoreCaseAndPeriodoAndUsuario_IdUsuarioAndEstadoIgnoreCaseAndIdCategoriaNot(
            String nombre, String periodo, Integer idUsuario, String estado, Integer idCategoria
    );
}
