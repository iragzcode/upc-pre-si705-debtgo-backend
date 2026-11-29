package com.empresa.interfaces.dto.categoria;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaGastoRequestDTO {

    @Schema(example = "Alimentación")
    @NotBlank(message = "El nombre de la categoría es obligatorio")
    @Size(max = 100, message = "El nombre no debe exceder 100 caracteres")
    private String nombre;

    @Schema(example = "800.00")
    @NotNull(message = "El límite de gasto es obligatorio")
    @Positive(message = "El límite de gasto debe ser mayor a cero")
    private BigDecimal limiteGasto;

    @Schema(example = "2026-11")
    @NotBlank(message = "El periodo es obligatorio (formato YYYY-MM)")
    @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])$", message = "El periodo debe tener formato YYYY-MM")
    private String periodo;

    @Schema(example = "80", description = "Umbral porcentual preventivo opcional (1-100, por defecto 80)")
    @Min(value = 1, message = "El umbral mínimo es 1%")
    @Max(value = 100, message = "El umbral máximo es 100%")
    private Integer umbralPorcentaje;
}
