package com.empresa.interfaces.dto.deuda;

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
public class DeudaResponseDTO {
    private Integer idDeuda;
    private String descripcion;
    private BigDecimal monto;
    private BigDecimal saldoPendiente;
    private Integer cuotas;
    private BigDecimal tasaInteres;
    private LocalDate fechaInicio;
    private LocalDate fechaVencimiento;
    private String estado;
    private Integer idDataCatalogo;
    private String tipoDeuda;
    private Integer idUsuario;
    private Long cuotasPagadas;
    private Long cuotasPendientes;
}
