package com.empresa.interfaces.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OpcionMenuDTO {
    private Integer idOpcion;
    private String nombre;
    private String ruta;
    private Integer tipo;
}
