package com.empresa.interfaces.dto.categoria;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaGastoResponseDTO {
    private Integer idCategoria;
    private Integer idUsuario;
    private String nombre;
    private BigDecimal limiteGasto;
    private String periodo;
    private String estado;
    private BigDecimal gastoAcumulado;
    private BigDecimal presupuestoDisponible;
    private BigDecimal porcentajeConsumido;
    private Integer umbralPorcentaje;
}
