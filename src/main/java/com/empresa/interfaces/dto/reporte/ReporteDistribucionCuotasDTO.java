package com.empresa.interfaces.dto.reporte;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReporteDistribucionCuotasDTO {

    private List<String> labels;
    private List<Long> cantidades;
    private List<BigDecimal> montos;
    private long totalCuotas;
    private long cuotasPagadas;
    private long cuotasPendientes;
    private long cuotasVencidas;
    private BigDecimal montoPagado;
    private BigDecimal montoPendiente;
    private BigDecimal montoVencido;
}
