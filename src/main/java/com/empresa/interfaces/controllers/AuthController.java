package com.empresa.interfaces.controllers;

import com.empresa.application.services.AuthService;
import com.empresa.interfaces.dto.auth.AuthResponseDTO;
import com.empresa.interfaces.dto.auth.SignInRequestDTO;
import com.empresa.interfaces.dto.auth.SignUpRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Registro de usuarios y autenticación JWT con roles y opciones de menú")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Registrar nuevo usuario", description = "Crea una cuenta nueva encriptando la contraseña con BCrypt, asigna el rol inicial y retorna el JWT.")
    @PostMapping("/sign-up")
    public ResponseEntity<AuthResponseDTO> signUp(@Valid @RequestBody SignUpRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.signUp(request));
    }

    @Operation(summary = "Iniciar sesión", description = "Autentica al usuario activo y retorna el Bearer Token JWT junto con sus roles y opciones de menú.")
    @PostMapping("/sign-in")
    public ResponseEntity<AuthResponseDTO> signIn(@Valid @RequestBody SignInRequestDTO request) {
        return ResponseEntity.ok(authService.signIn(request));
    }
}
