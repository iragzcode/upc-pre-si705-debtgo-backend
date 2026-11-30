package com.empresa.infrastructure.repositories;

import com.empresa.domain.model.Gasto;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface GastoRepository extends JpaRepository<Gasto, Integer>, JpaSpecificationExecutor<Gasto> {

    @Override
    @EntityGraph(attributePaths = {"categoria"})
    List<Gasto> findAll(Specification<Gasto> spec, Sort sort);

    @EntityGraph(attributePaths = {"categoria", "categoria.usuario"})
    Optional<Gasto> findWithCategoriaByIdGasto(Integer idGasto);

    @EntityGraph(attributePaths = {"categoria"})
    @Query("SELECT g FROM Gasto g WHERE g.categoria.usuario.idUsuario = :idUsuario "
            + "AND LOWER(g.estado) = 'activo' "
            + "AND (:idCategoria IS NULL OR g.categoria.idCategoria = :idCategoria) "
            + "AND (:periodo IS NULL OR g.categoria.periodo = :periodo) "
            + "AND (:fechaInicio IS NULL OR g.fechaGasto >= :fechaInicio) "
            + "AND (:fechaFin IS NULL OR g.fechaGasto <= :fechaFin) "
            + "ORDER BY g.fechaGasto DESC, g.idGasto DESC")
    List<Gasto> findActivosByUsuarioWithFilters(
            @Param("idUsuario") Integer idUsuario,
            @Param("idCategoria") Integer idCategoria,
            @Param("periodo") String periodo,
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin
    );

    @Query("SELECT COALESCE(SUM(g.monto), 0) FROM Gasto g "
            + "WHERE g.categoria.idCategoria = :idCategoria "
            + "AND LOWER(g.estado) = 'activo' "
            + "AND g.fechaGasto >= :inicio AND g.fechaGasto <= :fin")
    BigDecimal sumarConsumoPorCategoriaYRango(
            @Param("idCategoria") Integer idCategoria,
            @Param("inicio") LocalDate inicio,
            @Param("fin") LocalDate fin
    );

    @Query("SELECT COALESCE(SUM(g.monto), 0) FROM Gasto g "
            + "WHERE g.categoria.idCategoria = :idCategoria AND LOWER(g.estado) = 'activo'")
    BigDecimal sumarConsumoTotalPorCategoria(@Param("idCategoria") Integer idCategoria);

    boolean existsByCategoria_IdCategoriaAndEstadoIgnoreCase(Integer idCategoria, String estado);
}
