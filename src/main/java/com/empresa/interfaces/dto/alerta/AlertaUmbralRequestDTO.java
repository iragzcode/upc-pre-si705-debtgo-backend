package com.empresa.interfaces.dto.alerta;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertaUmbralRequestDTO {

    @Schema(example = "85")
    @NotNull(message = "El umbral porcentual es obligatorio")
    @Min(value = 1, message = "El umbral debe ser al menos 1%")
    @Max(value = 100, message = "El umbral no puede superar 100%")
    private Integer umbralPorcentaje;
}
