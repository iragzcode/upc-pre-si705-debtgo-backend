package com.empresa.interfaces.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignInRequestDTO {

    @Schema(example = "cruiz")
    @NotBlank(message = "El login no puede estar vacío")
    private String login;

    @Schema(example = "123456")
    @NotBlank(message = "La contraseña no puede estar vacía")
    private String password;
}
