package com.empresa.interfaces.dto.catalogo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecursoEducativoRequestDTO {

    @Schema(example = "Cómo reducir intereses en tarjetas de crédito")
    @NotBlank(message = "El título es obligatorio")
    @Size(max = 200)
    private String titulo;

    @Schema(example = "Guía práctica para amortizar capital y evitar pagos mínimos.")
    @NotBlank(message = "El contenido es obligatorio")
    private String contenido;

    @Schema(example = "https://debtgo.com/recursos/tarjetas-guia")
    @NotBlank(message = "La URL es obligatoria")
    @Size(max = 255)
    private String url;

    @Schema(example = "11")
    @NotNull(message = "El tipo de recurso (idDataCatalogo) es obligatorio")
    @Positive(message = "El idDataCatalogo debe ser positivo")
    private Integer idDataCatalogo;
}
