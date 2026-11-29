package com.empresa.interfaces.dto.deuda;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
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
public class ConsolidacionRequestDTO {

    @Schema(example = "[1, 2]")
    @NotEmpty(message = "Debe seleccionar al menos una deuda a consolidar")
    private List<@NotNull @Positive Integer> idsDeudasAProcesar;

    @Schema(example = "12")
    @NotNull(message = "El nuevo plazo en meses es obligatorio")
    @Min(value = 1, message = "El plazo debe ser al menos 1 mes")
    @Max(value = 360, message = "El plazo máximo es 360 meses")
    private Integer nuevoPlazoMeses;

    @Schema(example = "4500.00")
    @NotNull(message = "El ingreso mensual declarado es obligatorio")
    @Positive(message = "El ingreso mensual debe ser mayor a cero")
    private BigDecimal ingresoMensualDeclarado;

    @Schema(example = "1")
    @NotNull(message = "El tipo de deuda refinanciada (idDataCatalogo) es obligatorio")
    @Positive
    private Integer idDataCatalogoRefinanciacion;
}
