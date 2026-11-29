package com.empresa.interfaces.dto.deuda;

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
public class DeudaSimulacionResponseDTO {
    private BigDecimal monto;
    private Integer cuotas;
    private BigDecimal tasaInteres;
    private BigDecimal cuotaMensual;
    private BigDecimal totalIntereses;
    private BigDecimal totalAPagar;
    private List<CuotaSimuladaDTO> cronograma;
}
