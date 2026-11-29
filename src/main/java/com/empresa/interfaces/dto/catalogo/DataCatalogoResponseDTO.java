package com.empresa.interfaces.dto.catalogo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataCatalogoResponseDTO {
    private Integer idDataCatalogo;
    private String descripcion;
    private String estado;
    private Integer idCatalogo;
    private String catalogoDescripcion;
}
