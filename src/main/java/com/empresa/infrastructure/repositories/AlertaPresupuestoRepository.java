package com.empresa.infrastructure.repositories;

import com.empresa.domain.model.AlertaPresupuesto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlertaPresupuestoRepository extends JpaRepository<AlertaPresupuesto, Integer> {

    @EntityGraph(attributePaths = {"categoria", "usuario"})
    Optional<AlertaPresupuesto> findWithDetailsByIdAlerta(Integer idAlerta);

    @EntityGraph(attributePaths = {"categoria"})
    @Query("SELECT a FROM AlertaPresupuesto a WHERE a.usuario.idUsuario = :idUsuario "
            + "AND LOWER(a.estado) = 'activo' "
            + "AND (:soloNoLeidas = false OR a.leida = false) "
            + "AND (:nivel IS NULL OR LOWER(a.nivel) = LOWER(CAST(:nivel AS string))) "
            + "ORDER BY a.fechaAlerta DESC, a.idAlerta DESC")
    List<AlertaPresupuesto> findByUsuarioWithFilters(
            @Param("idUsuario") Integer idUsuario,
            @Param("soloNoLeidas") boolean soloNoLeidas,
            @Param("nivel") String nivel
    );

    Optional<AlertaPresupuesto> findTopByCategoria_IdCategoriaAndUsuario_IdUsuarioAndEstadoIgnoreCaseOrderByFechaAlertaDesc(
            Integer idCategoria, Integer idUsuario, String estado
    );

    Optional<AlertaPresupuesto> findTopByCategoria_IdCategoriaAndUsuario_IdUsuarioAndNivelIgnoreCaseAndEstadoIgnoreCaseOrderByFechaAlertaDesc(
            Integer idCategoria, Integer idUsuario, String nivel, String estado
    );
}
