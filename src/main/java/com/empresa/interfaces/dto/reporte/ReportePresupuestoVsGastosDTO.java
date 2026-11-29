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
public class ReportePresupuestoVsGastosDTO {

    private String periodo;
    private List<String> labels;
    private List<BigDecimal> limitesPresupuesto;
    private List<BigDecimal> gastosAcumulados;
    private BigDecimal totalPresupuestado;
    private BigDecimal totalGastado;
    private List<ItemCategoriaDTO> detalle;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ItemCategoriaDTO {
        private Integer idCategoria;
        private String categoria;
        private String periodo;
        private BigDecimal limiteGasto;
        private BigDecimal gastoAcumulado;
        private BigDecimal presupuestoDisponible;
        private BigDecimal porcentajeConsumido;
    }
}
