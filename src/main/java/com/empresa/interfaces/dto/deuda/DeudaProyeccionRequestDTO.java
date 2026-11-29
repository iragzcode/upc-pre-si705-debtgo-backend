package com.empresa.interfaces.dto.deuda;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeudaProyeccionRequestDTO {

    @Schema(example = "150.00", description = "Abono adicional mensual al capital")
    @NotNull(message = "El abono adicional mensual es obligatorio")
    @DecimalMin(value = "0.00", message = "El abono adicional no puede ser negativo")
    private BigDecimal abonoAdicionalMensual;

    @Schema(example = "200.00", description = "Abono extraordinario inmediato opcional")
    @DecimalMin(value = "0.00", message = "El abono extraordinario inicial no puede ser negativo")
    private BigDecimal abonoExtraordinarioInicial;
}
