package com.empresa.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad JPA mapeada a la tabla intermedia {@code rol_has_opcion}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "rol_has_opcion",
        uniqueConstraints = @UniqueConstraint(name = "uk_rol_opcion", columnNames = {"idRol", "idOpcion"})
)
public class RolHasOpcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idRolOpcion")
    private Integer idRolOpcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idRol", nullable = false)
    private Rol rol;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idOpcion", nullable = false)
    private Opcion opcion;
}
