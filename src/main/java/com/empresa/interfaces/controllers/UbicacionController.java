package com.empresa.interfaces.controllers;

import com.empresa.application.services.CatalogoService;
import com.empresa.interfaces.dto.catalogo.PaisResponseDTO;
import com.empresa.interfaces.dto.catalogo.UbigeoResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Ubicación (Países y Ubigeos)", description = "Catálogos públicos de países y ubigeos para formularios de registro y perfil")
public class UbicacionController {

    private final CatalogoService catalogoService;

    @Operation(summary = "Listar países", description = "Retorna la lista completa de países.")
    @GetMapping("/paises")
    public ResponseEntity<List<PaisResponseDTO>> listarPaises() {
        return ResponseEntity.ok(catalogoService.listarPaises());
    }

    @Operation(summary = "Listar ubigeos", description = "Retorna los ubigeos (código de 6 caracteres), filtrables opcionalmente por idPais.")
    @GetMapping("/ubigeos")
    public ResponseEntity<List<UbigeoResponseDTO>> listarUbigeos(@RequestParam(required = false) Integer idPais) {
        return ResponseEntity.ok(catalogoService.listarUbigeos(idPais));
    }
}
