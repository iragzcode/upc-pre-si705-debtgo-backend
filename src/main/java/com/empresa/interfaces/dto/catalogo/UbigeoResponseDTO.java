package com.empresa.interfaces.dto.catalogo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UbigeoResponseDTO {
    private String idUbigeo;
    private String departamento;
    private String provincia;
    private String distrito;
    private Integer idPais;
    private String paisNombre;
}
