package com.empresa.infrastructure.repositories;

import com.empresa.domain.model.Pago;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Integer> {

    @EntityGraph(attributePaths = {"deuda", "deuda.usuario"})
    Optional<Pago> findWithDeudaByIdPago(Integer idPago);

    List<Pago> findByDeuda_IdDeudaOrderByNumeroCuotaAsc(Integer idDeuda);

    List<Pago> findByDeuda_IdDeudaAndEstadoIgnoreCaseOrderByNumeroCuotaAsc(Integer idDeuda, String estado);

    @EntityGraph(attributePaths = {"deuda"})
    @Query("SELECT p FROM Pago p WHERE p.deuda.usuario.idUsuario = :idUsuario "
            + "AND (:estado IS NULL OR LOWER(p.estado) = LOWER(CAST(:estado AS string))) "
            + "AND (:fechaInicio IS NULL OR p.fechaVencimiento >= :fechaInicio) "
            + "AND (:fechaFin IS NULL OR p.fechaVencimiento <= :fechaFin) "
            + "ORDER BY p.fechaVencimiento ASC, p.numeroCuota ASC")
    List<Pago> findByUsuarioWithFilters(
            @Param("idUsuario") Integer idUsuario,
            @Param("estado") String estado,
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin
    );

    long countByDeuda_IdDeudaAndEstadoIgnoreCase(Integer idDeuda, String estado);

    @Query("SELECT p FROM Pago p WHERE p.deuda.usuario.idUsuario = :idUsuario")
    List<Pago> findAllByUsuarioId(@Param("idUsuario") Integer idUsuario);
}
