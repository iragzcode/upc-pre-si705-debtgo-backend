package com.empresa.interfaces.controllers;

import com.empresa.application.services.AlertaPresupuestoService;
import com.empresa.interfaces.dto.alerta.AlertaPresupuestoResponseDTO;
import com.empresa.interfaces.dto.alerta.AlertaUmbralRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/alertas")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'CLIENTE_PREMIUM', 'CLIENTE_ESTANDAR')")
@Tag(name = "Alertas de Presupuesto (HU12)", description = "Configuración de umbrales preventivos, consulta y marcado de alertas")
public class AlertaPresupuestoController {

    private final AlertaPresupuestoService alertaService;

    @Operation(summary = "Listar alertas de presupuesto", description = "Lista las alertas del usuario autenticado, filtrables por estado de lectura y nivel (Normal, Advertencia, Crítico).")
    @GetMapping
    public ResponseEntity<List<AlertaPresupuestoResponseDTO>> listar(
            @RequestParam(defaultValue = "false") boolean soloNoLeidas,
            @RequestParam(required = false) String nivel) {
        return ResponseEntity.ok(alertaService.listarPorUsuarioAutenticado(soloNoLeidas, nivel));
    }

    @Operation(summary = "Configurar umbral porcentual en categoría", description = "Define el umbral porcentual (1-100) sobre una categoría de HU04 y evalúa el consumo actual.")
    @PutMapping("/categorias/{idCategoria}/umbral")
    public ResponseEntity<AlertaPresupuestoResponseDTO> configurarUmbral(
            @PathVariable Integer idCategoria,
            @Valid @RequestBody AlertaUmbralRequestDTO request) {
        return ResponseEntity.ok(alertaService.configurarUmbral(idCategoria, request));
    }

    @Operation(summary = "Marcar alerta como leída", description = "Marca una alerta como leída (leida = true) retornando HTTP 204 No Content.")
    @PatchMapping("/{id}/leer")
    public ResponseEntity<Void> marcarComoLeida(@PathVariable Integer id) {
        alertaService.marcarComoLeida(id);
        return ResponseEntity.noContent().build();
    }
}
