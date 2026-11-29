package com.empresa.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad JPA mapeada a la tabla {@code ubigeo}.
 * El identificador {@code idUbigeo} es un código VARCHAR(6) sin auto-incremento.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ubigeo")
public class Ubigeo {

    @Id
    @Column(name = "idUbigeo", nullable = false, length = 6)
    private String idUbigeo;

    @Column(name = "departamento", nullable = false, length = 45)
    private String departamento;

    @Column(name = "provincia", nullable = false, length = 45)
    private String provincia;

    @Column(name = "distrito", nullable = false, length = 45)
    private String distrito;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idPais", nullable = false)
    private Pais pais;
}
