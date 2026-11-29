package com.empresa.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Entidad JPA mapeada a la tabla {@code alerta_presupuesto}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "alerta_presupuesto")
public class AlertaPresupuesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idAlerta")
    private Integer idAlerta;

    @Column(name = "umbral_porcentaje", nullable = false)
    private Integer umbralPorcentaje = 80;

    @Column(name = "mensaje", nullable = false, length = 255)
    private String mensaje;

    @Column(name = "nivel", nullable = false, length = 20)
    private String nivel = "Advertencia";

    @Column(name = "leida", nullable = false, columnDefinition = "TINYINT(1)")
    private Boolean leida = false;

    @Column(name = "fecha_alerta", nullable = false)
    private LocalDateTime fechaAlerta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idCategoria", nullable = false)
    private CategoriaGasto categoria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idUsuario", nullable = false)
    private Usuario usuario;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "Activo";

    @PrePersist
    protected void onCreate() {
        if (this.fechaAlerta == null) {
            this.fechaAlerta = LocalDateTime.now();
        }
        if (this.leida == null) {
            this.leida = false;
        }
    }
}
