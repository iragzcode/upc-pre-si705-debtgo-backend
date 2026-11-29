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
public class DeudaProyeccionResponseDTO {
    private Integer idDeuda;
    private String descripcionDeuda;
    private BigDecimal saldoActualBase;
    private BigDecimal tasaInteres;
    private Integer cuotasPendientesActuales;
    private Integer nuevoPlazoMeses;
    private Integer mesesReducidos;
    private BigDecimal cuotaBaseMensual;
    private BigDecimal cuotaConAbonoAdicional;
    private BigDecimal interesesEscenarioActual;
    private BigDecimal interesesEscenarioProyectado;
    private BigDecimal ahorroIntereses;
    private List<CuotaSimuladaDTO> cronogramaProyectado;
}
