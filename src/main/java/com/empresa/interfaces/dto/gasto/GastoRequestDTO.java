package com.empresa.interfaces.dto.gasto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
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
public class GastoRequestDTO {

    @Schema(example = "Compra semanal de supermercado")
    @NotBlank(message = "La descripción del gasto es obligatoria")
    @Size(max = 200)
    private String descripcion;

    @Schema(example = "150.00")
    @NotNull(message = "El monto es obligatorio")
    @Positive(message = "El monto debe ser mayor a cero")
    private BigDecimal monto;

    @Schema(example = "2026-11-26")
    @NotNull(message = "La fecha del gasto es obligatoria")
    private LocalDate fechaGasto;

    @Schema(example = "2")
    @NotNull(message = "La categoría del gasto es obligatoria")
    @Positive(message = "El idCategoria debe ser positivo")
    private Integer idCategoria;
}
