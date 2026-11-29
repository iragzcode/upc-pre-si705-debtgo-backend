package com.empresa.interfaces.controllers;

import com.empresa.application.services.CatalogoService;
import com.empresa.interfaces.dto.catalogo.CatalogoResponseDTO;
import com.empresa.interfaces.dto.catalogo.DataCatalogoResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/catalogos")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'CLIENTE_PREMIUM', 'CLIENTE_ESTANDAR')")
@Tag(name = "Catálogos Maestros", description = "Consulta de catálogos e ítems de data_catalogo para selectores de Angular")
public class CatalogoController {

    private final CatalogoService catalogoService;

    @Operation(summary = "Listar catálogos activos", description = "Retorna los catálogos maestros activos del sistema.")
    @GetMapping
    public ResponseEntity<List<CatalogoResponseDTO>> listarCatalogos() {
        return ResponseEntity.ok(catalogoService.listarCatalogosActivos());
    }

    @Operation(summary = "Listar ítems por catálogo", description = "Retorna los registros activos de data_catalogo filtrados por idCatalogo (ej. 1 = Tipo de Deuda, 6 = Tipo de Recurso Educativo).")
    @GetMapping("/{idCatalogo}/items")
    public ResponseEntity<List<DataCatalogoResponseDTO>> listarItemsPorCatalogo(@PathVariable Integer idCatalogo) {
        return ResponseEntity.ok(catalogoService.listarItemsPorCatalogo(idCatalogo));
    }
}
