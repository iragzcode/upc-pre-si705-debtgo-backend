package com.empresa.interfaces.dto.catalogo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaisResponseDTO {
    private Integer idPais;
    private String iso;
    private String nombre;
}
