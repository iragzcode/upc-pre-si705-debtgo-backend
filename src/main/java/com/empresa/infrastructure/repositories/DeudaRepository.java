package com.empresa.infrastructure.repositories;

import com.empresa.domain.model.Deuda;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DeudaRepository extends JpaRepository<Deuda, Integer> {

    @EntityGraph(attributePaths = {"dataCatalogo", "dataCatalogo.catalogo", "usuario"})
    Optional<Deuda> findWithDetailsByIdDeuda(Integer idDeuda);

    @EntityGraph(attributePaths = {"dataCatalogo"})
    @Query("SELECT d FROM Deuda d WHERE d.usuario.idUsuario = :idUsuario "
            + "ORDER BY d.fechaVencimiento ASC, d.idDeuda DESC")
    List<Deuda> findAllByUsuarioId(@Param("idUsuario") Integer idUsuario);

    @EntityGraph(attributePaths = {"dataCatalogo"})
    @Query("SELECT d FROM Deuda d WHERE d.usuario.idUsuario = :idUsuario "
            + "AND (:estado IS NULL OR LOWER(d.estado) = LOWER(CAST(:estado AS string))) "
            + "AND (:fechaInicio IS NULL OR d.fechaInicio >= :fechaInicio) "
            + "AND (:fechaFin IS NULL OR d.fechaVencimiento <= :fechaFin) "
            + "ORDER BY d.fechaVencimiento ASC, d.idDeuda DESC")
    List<Deuda> findByUsuarioWithFilters(
            @Param("idUsuario") Integer idUsuario,
            @Param("estado") String estado,
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin
    );

    @EntityGraph(attributePaths = {"dataCatalogo"})
    @Query("SELECT d FROM Deuda d WHERE d.usuario.idUsuario = :idUsuario AND LOWER(d.estado) = 'activo' ORDER BY d.fechaVencimiento ASC")
    List<Deuda> findActivasByUsuario(@Param("idUsuario") Integer idUsuario);

    @EntityGraph(attributePaths = {"dataCatalogo", "usuario"})
    @Query("SELECT d FROM Deuda d WHERE d.usuario.dni = :dni AND LOWER(d.estado) = 'activo' "
            + "AND d.fechaInicio >= :fechaInicio AND d.fechaInicio <= :fechaFin ORDER BY d.fechaInicio ASC")
    List<Deuda> findActivasByDniAndRangoFechas(
            @Param("dni") String dni,
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin
    );
}
