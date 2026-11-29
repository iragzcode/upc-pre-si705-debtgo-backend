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
public class ReporteResumenDeudasDTO {

    private List<String> labels;
    private List<BigDecimal> montosPagados;
    private List<BigDecimal> saldosPendientes;
    private BigDecimal montoTotalOriginal;
    private BigDecimal totalPagado;
    private BigDecimal saldoPendienteTotal;
    private BigDecimal porcentajeAvanceGlobal;
    private List<ItemDeudaDTO> deudas;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ItemDeudaDTO {
        private Integer idDeuda;
        private String descripcion;
        private String tipoDeuda;
        private BigDecimal montoOriginal;
        private BigDecimal montoPagado;
        private BigDecimal saldoPendiente;
        private String estado;
        private BigDecimal porcentajePagado;
    }
}
