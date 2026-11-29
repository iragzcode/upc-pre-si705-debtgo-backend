package com.empresa.interfaces.controllers;

import com.empresa.application.services.PagoService;
import com.empresa.interfaces.dto.pago.PagoEjecucionResponseDTO;
import com.empresa.interfaces.dto.pago.PagoResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/pagos")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'CLIENTE_PREMIUM', 'CLIENTE_ESTANDAR')")
@Tag(name = "Pagos y Cuotas (HU18)", description = "Consulta de cronogramas reales y ejecución transaccional de pagos de cuotas")
public class PagoController {

    private final PagoService pagoService;

    @Operation(summary = "Listar cuotas de una deuda (HU18)", description = "Lista las cuotas reales generadas para una deuda, validando propiedad del usuario autenticado.")
    @GetMapping("/deuda/{idDeuda}")
    public ResponseEntity<List<PagoResponseDTO>> listarPorDeuda(
            @PathVariable Integer idDeuda,
            @RequestParam(required = false) String estado) {
        return ResponseEntity.ok(pagoService.listarPorDeuda(idDeuda, estado));
    }

    @Operation(summary = "Listar cuotas del usuario con filtros", description = "Filtra cuotas por estado (Pendiente/Pagado) y rango de fecha de vencimiento.")
    @GetMapping
    public ResponseEntity<List<PagoResponseDTO>> listarConFiltros(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return ResponseEntity.ok(pagoService.listarConFiltros(estado, fechaInicio, fechaFin));
    }

    @Operation(summary = "Pagar una cuota (HU18)", description = "Cambia la cuota a 'Pagado', registra fecha_pago actual y descuenta el monto de deuda.saldo_pendiente.")
    @PatchMapping("/{idPago}/pagar")
    public ResponseEntity<PagoEjecucionResponseDTO> pagarCuota(@PathVariable Integer idPago) {
        return ResponseEntity.ok(pagoService.pagarCuota(idPago));
    }
}
