package com.empresa.interfaces.controllers;

import com.empresa.application.services.CategoriaGastoService;
import com.empresa.interfaces.dto.categoria.CategoriaGastoRequestDTO;
import com.empresa.interfaces.dto.categoria.CategoriaGastoResponseDTO;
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
@RequestMapping("/api/v1/categorias-gasto")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'CLIENTE_PREMIUM', 'CLIENTE_ESTANDAR')")
@Tag(name = "Categorías de Gasto (HU04)", description = "CRUD de categorías y presupuestos mensuales por usuario autenticado")
public class CategoriaGastoController {

    private final CategoriaGastoService categoriaGastoService;

    @Operation(summary = "Listar categorías de gasto", description = "Retorna las categorías activas del usuario autenticado con su consumo acumulado, saldo disponible y umbral.")
    @GetMapping
    public ResponseEntity<List<CategoriaGastoResponseDTO>> listar(
            @RequestParam(required = false) String periodo) {
        return ResponseEntity.ok(categoriaGastoService.listarPorUsuarioAutenticado(periodo));
    }

    @Operation(summary = "Obtener categoría por ID", description = "Obtiene el detalle presupuestario de una categoría del usuario autenticado.")
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaGastoResponseDTO> obtenerPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(categoriaGastoService.obtenerPorId(id));
    }

    @Operation(summary = "Crear categoría de gasto", description = "Crea una nueva categoría con límite mensual y umbral preventivo para el usuario autenticado.")
    @PostMapping
    public ResponseEntity<CategoriaGastoResponseDTO> crear(@Valid @RequestBody CategoriaGastoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaGastoService.crear(request));
    }

    @Operation(summary = "Actualizar categoría de gasto", description = "Actualiza nombre, límite, periodo o umbral de una categoría existente.")
    @PutMapping("/{id}")
    public ResponseEntity<CategoriaGastoResponseDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody CategoriaGastoRequestDTO request) {
        return ResponseEntity.ok(categoriaGastoService.actualizar(id, request));
    }

    @Operation(summary = "Eliminar categoría de gasto", description = "Elimina una categoría si no posee gastos activos asociados.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        categoriaGastoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
