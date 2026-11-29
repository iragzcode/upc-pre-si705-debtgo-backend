package com.empresa.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Entidad JPA mapeada a la tabla {@code usuario}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idUsuario")
    private Integer idUsuario;

    @Column(name = "nombres", nullable = false, length = 100)
    private String nombres;

    @Column(name = "apellidos", nullable = false, length = 100)
    private String apellidos;

    @Column(name = "dni", nullable = false, length = 8, unique = true)
    private String dni;

    @Column(name = "login", nullable = false, length = 30, unique = true)
    private String login;

    @Column(name = "password", nullable = false, length = 200)
    private String password;

    @Column(name = "correo", nullable = false, length = 80, unique = true)
    private String correo;

    @Column(name = "fechaRegistro", nullable = false)
    private LocalDate fechaRegistro;

    @Column(name = "fechaNacimiento", nullable = false)
    private LocalDate fechaNacimiento;

    @Column(name = "direccion", nullable = false, length = 200)
    private String direccion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idUbigeo", nullable = false)
    private Ubigeo ubigeo;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "Activo";

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "usuario_has_rol",
            joinColumns = @JoinColumn(name = "idUsuario"),
            inverseJoinColumns = @JoinColumn(name = "idRol")
    )
    private Set<Rol> roles = new HashSet<>();

    public String getNombreCompleto() {
        return this.nombres + " " + this.apellidos;
    }
}
