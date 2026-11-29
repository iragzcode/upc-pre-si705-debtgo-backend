package com.empresa.interfaces.dto.catalogo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CatalogoResponseDTO {
    private Integer idCatalogo;
    private String descripcion;
    private String estado;
}
