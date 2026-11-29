package com.empresa.interfaces.dto.deuda;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanPagoRequestDTO {

    @Schema(example = "1500.00")
    @NotNull(message = "El monto disponible es obligatorio")
    @Positive(message = "El monto disponible debe ser mayor a cero")
    private BigDecimal montoDisponible;
}
