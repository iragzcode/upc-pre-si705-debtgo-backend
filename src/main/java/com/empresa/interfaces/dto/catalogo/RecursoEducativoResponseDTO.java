package com.empresa.interfaces.dto.catalogo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecursoEducativoResponseDTO {
    private Integer idRecurso;
    private String titulo;
    private String contenido;
    private String url;
    private Integer idDataCatalogo;
    private String tipoRecurso;
    private String estado;
    private LocalDateTime fechaCreacion;
}
