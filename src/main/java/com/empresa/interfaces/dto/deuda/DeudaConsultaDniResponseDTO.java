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
public class DeudaConsultaDniResponseDTO {

    private String mensaje;
    private List<DeudaDetalleDTO> deudas;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeudaDetalleDTO {
        private Integer idDeuda;
        private String dniCliente;
        private String descripcion;
        private String origenEntidad;
        private LocalDate fechaInicio;
        private LocalDate fechaVencimiento;
        private BigDecimal montoOriginal;
        private BigDecimal saldoPendiente;
    }
}
