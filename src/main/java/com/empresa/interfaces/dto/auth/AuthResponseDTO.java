package com.empresa.interfaces.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDTO {
    private String token;
    private String type;
    private Integer idUsuario;
    private String login;
    private String nombreCompleto;
    private String correo;
    private List<String> roles;
    private List<OpcionMenuDTO> opciones;
}
