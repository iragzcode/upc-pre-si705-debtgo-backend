package com.empresa.interfaces.dto.gasto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GastoResponseDTO {
    private Integer idGasto;
    private String descripcion;
    private BigDecimal monto;
    private LocalDate fechaGasto;
    private Integer idCategoria;
    private String categoriaNombre;
    private String periodo;
    private String estado;
    private BigDecimal totalAcumuladoCategoria;
    private BigDecimal limiteCategoria;
    private boolean alertaGenerada;
    private String mensajeAlerta;
}
