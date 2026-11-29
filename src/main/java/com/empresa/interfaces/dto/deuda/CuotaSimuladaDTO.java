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
public class CuotaSimuladaDTO {
    private Integer numeroCuota;
    private BigDecimal montoCuota;
    private BigDecimal capital;
    private BigDecimal interes;
    private BigDecimal saldoRestante;
    private LocalDate fechaVencimiento;
    private String estado;
}
