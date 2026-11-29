package com.empresa.interfaces.dto.deuda;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanPagoResponseDTO {

    private Integer idUsuario;
    private BigDecimal montoDisponible;
    private BigDecimal montoUtilizado;
    private BigDecimal saldoDisponible;
    private Integer totalDeudasEvaluadas;
    private List<PlanPagoDetalleDTO> detallePlan;
    private String mensaje;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlanPagoDetalleDTO {
        private Integer prioridad;
        private Integer idDeuda;
        private String descripcion;
        private BigDecimal saldoPendiente;
        private BigDecimal tasaInteres;
        private LocalDate fechaVencimiento;
        private String situacion;
        private BigDecimal pagoRecomendado;
        private String tipoPago;
        private String motivoPrioridad;
    }
}
