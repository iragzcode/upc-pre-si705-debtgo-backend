package com.empresa.interfaces.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignUpRequestDTO {

    @Schema(example = "Lucia")
    @NotBlank(message = "Los nombres son obligatorios")
    @Size(max = 100)
    private String nombres;

    @Schema(example = "Mendoza Paredes")
    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 100)
    private String apellidos;

    @Schema(example = "72345678")
    @NotBlank(message = "El DNI es obligatorio")
    @Pattern(regexp = "\\d{8}", message = "El DNI debe contener exactamente 8 dígitos")
    private String dni;

    @Schema(example = "lmendoza")
    @NotBlank(message = "El login es obligatorio")
    @Size(min = 3, max = 30, message = "El login debe tener entre 3 y 30 caracteres")
    private String login;

    @Schema(example = "ClaveSegura2026!")
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, max = 100, message = "La contraseña debe tener al menos 6 caracteres")
    private String password;

    @Schema(example = "lucia.mendoza@mail.com")
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato válido")
    @Size(max = 80)
    private String correo;

    @Schema(example = "1999-05-20")
    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe estar en el pasado")
    private LocalDate fechaNacimiento;

    @Schema(example = "Av. Arequipa 1250")
    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 200)
    private String direccion;

    @Schema(example = "150114")
    @NotBlank(message = "El código de ubigeo es obligatorio")
    @Size(min = 6, max = 6, message = "El código de ubigeo debe tener 6 caracteres")
    private String idUbigeo;
}
