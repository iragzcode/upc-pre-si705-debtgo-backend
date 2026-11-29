package com.empresa.interfaces.dto.deuda;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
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
public class DeudaRequestDTO {

    @Schema(example = "Préstamo personal BCP")
    @NotBlank(message = "La descripción de la deuda es obligatoria")
    @Size(max = 200)
    private String descripcion;

    @Schema(example = "3000.00")
    @NotNull(message = "El monto es obligatorio")
    @Positive(message = "El monto debe ser mayor a cero")
    private BigDecimal monto;

    @Schema(example = "12")
    @NotNull(message = "El número de cuotas es obligatorio")
    @Min(value = 1, message = "Debe haber al menos 1 cuota")
    @Max(value = 360, message = "El máximo permitido es 360 cuotas")
    private Integer cuotas;

    @Schema(example = "18.00")
    @NotNull(message = "La tasa de interés es obligatoria")
    @DecimalMin(value = "0.00", message = "La tasa de interés no puede ser negativa")
    private BigDecimal tasaInteres;

    @Schema(example = "2026-11-26")
    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDate fechaInicio;

    @Schema(example = "1", description = "ID de data_catalogo (Tipo de Deuda)")
    @NotNull(message = "El tipo de deuda (idDataCatalogo) es obligatorio")
    @Positive(message = "El idDataCatalogo debe ser positivo")
    private Integer idDataCatalogo;
}
