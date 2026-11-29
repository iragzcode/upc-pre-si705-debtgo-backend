package com.empresa.interfaces.controllers;

import com.empresa.application.services.CatalogoService;
import com.empresa.interfaces.dto.catalogo.RecursoEducativoRequestDTO;
import com.empresa.interfaces.dto.catalogo.RecursoEducativoResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/recursos-educativos")
@RequiredArgsConstructor
@Tag(name = "Recursos Educativos", description = "Gestión y consulta de contenido de educación financiera vinculado a data_catalogo")
public class RecursoEducativoController {

    private final CatalogoService catalogoService;

    @Operation(summary = "Listar recursos educativos", description = "Lista recursos educativos activos filtrables por tipo (idDataCatalogo).")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'CLIENTE_PREMIUM', 'CLIENTE_ESTANDAR')")
    public ResponseEntity<List<RecursoEducativoResponseDTO>> listar(
            @RequestParam(required = false) Integer idDataCatalogo) {
        return ResponseEntity.ok(catalogoService.listarRecursosEducativos(idDataCatalogo));
    }

    @Operation(summary = "Crear recurso educativo", description = "Crea un nuevo recurso educativo (solo Administrador).")
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<RecursoEducativoResponseDTO> crear(@Valid @RequestBody RecursoEducativoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogoService.crearRecursoEducativo(request));
    }

    @Operation(summary = "Actualizar recurso educativo", description = "Actualiza un recurso educativo existente (solo Administrador).")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<RecursoEducativoResponseDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody RecursoEducativoRequestDTO request) {
        return ResponseEntity.ok(catalogoService.actualizarRecursoEducativo(id, request));
    }

    @Operation(summary = "Desactivar recurso educativo", description = "Inactiva un recurso educativo (solo Administrador).")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        catalogoService.eliminarRecursoEducativo(id);
        return ResponseEntity.noContent().build();
    }
}
