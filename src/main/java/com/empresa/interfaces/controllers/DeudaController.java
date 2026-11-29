package com.empresa.interfaces.controllers;

import com.empresa.application.services.DeudaService;
import com.empresa.interfaces.dto.deuda.*;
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
@RequestMapping("/api/v1/deudas")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'CLIENTE_PREMIUM', 'CLIENTE_ESTANDAR')")
@Tag(name = "Deudas (HU05, HU25, HU01, HU03, HU08)", description = "Simulación, registro con generación automática de cuotas, proyección de ahorro y estrategias de pago")
public class DeudaController {

    private final DeudaService deudaService;

    @Operation(summary = "Simular cronograma de deuda (HU05)", description = "Calcula el cronograma de cuotas bajo Sistema Francés sin persistir en base de datos.")
    @PostMapping("/simular")
    public ResponseEntity<DeudaSimulacionResponseDTO> simular(@Valid @RequestBody DeudaSimulacionRequestDTO request) {
        return ResponseEntity.ok(deudaService.simularCronograma(request));
    }

    @Operation(summary = "Registrar deuda con cuotas automáticas (HU05)", description = "Persiste la deuda con saldo_pendiente = monto y genera automáticamente las N cuotas mensuales en estado Pendiente.")
    @PostMapping
    public ResponseEntity<DeudaResponseDTO> registrar(@Valid @RequestBody DeudaRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(deudaService.registrarConCuotas(request));
    }

    @Operation(summary = "Listar deudas del usuario", description = "Lista las deudas del usuario autenticado filtrables por estado y rango de fechas.")
    @GetMapping
    public ResponseEntity<List<DeudaResponseDTO>> listar(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return ResponseEntity.ok(deudaService.listarConFiltros(estado, fechaInicio, fechaFin));
    }

    @Operation(summary = "Obtener deuda por ID", description = "Obtiene el detalle completo de una deuda del usuario autenticado.")
    @GetMapping("/{id}")
    public ResponseEntity<DeudaResponseDTO> obtenerPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(deudaService.obtenerPorId(id));
    }

    @Operation(summary = "Actualizar deuda", description = "Actualiza los datos de una deuda perteneciente al usuario autenticado.")
    @PutMapping("/{id}")
    public ResponseEntity<DeudaResponseDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody DeudaRequestDTO request) {
        return ResponseEntity.ok(deudaService.actualizar(id, request));
    }

    @Operation(summary = "Eliminar deuda", description = "Elimina una deuda que aún no registre cuotas pagadas.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        deudaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Proyectar pago anticipado y ahorro (HU25)", description = "Toma el saldo_pendiente real de la deuda y proyecta reducción de plazo y ahorro de intereses con abonos adicionales.")
    @PostMapping("/{idDeuda}/proyectar")
    public ResponseEntity<DeudaProyeccionResponseDTO> proyectar(
            @PathVariable Integer idDeuda,
            @Valid @RequestBody DeudaProyeccionRequestDTO request) {
        return ResponseEntity.ok(deudaService.proyectarPagoAnticipado(idDeuda, request));
    }

    @Operation(summary = "Consolidar deudas activas (HU01)", description = "Unifica múltiples deudas activas usando su saldo_pendiente real y genera un nuevo cronograma.")
    @PostMapping("/consolidar")
    public ResponseEntity<DeudaConsolidadaResponseDTO> consolidar(@Valid @RequestBody ConsolidacionRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(deudaService.consolidarDeudas(request));
    }

    @Operation(summary = "Generar plan de pago priorizado (HU03)", description = "Distribuye un monto disponible entre las deudas activas priorizando vencimiento y tasa de interés.")
    @PostMapping("/plan-pago")
    public ResponseEntity<PlanPagoResponseDTO> generarPlanPago(@Valid @RequestBody PlanPagoRequestDTO request) {
        return ResponseEntity.ok(deudaService.generarPlanPago(request));
    }

    @Operation(summary = "Consultar deudas activas por DNI y fechas (HU08)", description = "Consulta deudas activas filtradas por DNI y rango de fecha de inicio.")
    @GetMapping("/consulta-dni")
    public ResponseEntity<DeudaConsultaDniResponseDTO> consultarPorDni(
            @RequestParam String dni,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return ResponseEntity.ok(deudaService.consultarPorDni(dni, fechaInicio, fechaFin));
    }
}
