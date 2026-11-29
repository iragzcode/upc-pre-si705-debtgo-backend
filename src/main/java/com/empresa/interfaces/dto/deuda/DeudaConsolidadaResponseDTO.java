package com.empresa.interfaces.dto.deuda;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeudaConsolidadaResponseDTO {
    private Integer idNuevaDeudaUnificada;
    private BigDecimal montoTotalConsolidado;
    private BigDecimal nuevaTasaInteresPonderada;
    private BigDecimal cuotaMensualProyectada;
    private Integer nuevoPlazoMeses;
    private String mensaje;
}
