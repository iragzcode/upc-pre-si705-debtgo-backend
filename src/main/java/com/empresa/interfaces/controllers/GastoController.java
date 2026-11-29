package com.empresa.interfaces.controllers;

import com.empresa.application.services.GastoService;
import com.empresa.interfaces.dto.gasto.GastoRequestDTO;
import com.empresa.interfaces.dto.gasto.GastoResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/gastos")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'CLIENTE_PREMIUM', 'CLIENTE_ESTANDAR')")
@Tag(name = "Gastos (HU12)", description = "Registro, actualización, eliminación y filtrado de gastos con evaluación transaccional de alertas")
public class GastoController {

    private final GastoService gastoService;

    @Operation(summary = "Listar gastos con filtros", description = "Lista los gastos activos del usuario autenticado filtrables por categoría, periodo y rango de fechas.")
    @GetMapping
    public ResponseEntity<List<GastoResponseDTO>> listar(
            @RequestParam(required = false) Integer idCategoria,
            @RequestParam(required = false) String periodo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return ResponseEntity.ok(gastoService.listarConFiltros(idCategoria, periodo, fechaInicio, fechaFin));
    }

    @Operation(summary = "Obtener gasto por ID", description = "Obtiene un gasto específico del usuario autenticado.")
    @GetMapping("/{id}")
    public ResponseEntity<GastoResponseDTO> obtenerPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(gastoService.obtenerPorId(id));
    }

    @Operation(summary = "Registrar gasto", description = "Registra un gasto y evalúa transaccionalmente el acumulado mensual; si alcanza o supera el umbral, genera una alerta automática.")
    @PostMapping
    public ResponseEntity<GastoResponseDTO> registrar(@Valid @RequestBody GastoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gastoService.registrar(request));
    }

    @Operation(summary = "Actualizar gasto", description = "Actualiza un gasto existente y reevalúa el consumo acumulado para alertas de presupuesto.")
    @PutMapping("/{id}")
    public ResponseEntity<GastoResponseDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody GastoRequestDTO request) {
        return ResponseEntity.ok(gastoService.actualizar(id, request));
    }

    @Operation(summary = "Eliminar gasto", description = "Elimina un gasto perteneciente al usuario autenticado.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        gastoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
