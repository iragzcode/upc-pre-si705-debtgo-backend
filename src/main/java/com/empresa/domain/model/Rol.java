package com.empresa.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * Entidad JPA mapeada a la tabla {@code rol}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "rol")
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idRol")
    private Integer idRol;

    @Column(name = "nombre", nullable = false, length = 45)
    private String nombre;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "Activo";

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "rol_has_opcion",
            joinColumns = @JoinColumn(name = "idRol"),
            inverseJoinColumns = @JoinColumn(name = "idOpcion")
    )
    private Set<Opcion> opciones = new HashSet<>();
}
