package com.empresa.interfaces.controllers;

import com.empresa.application.services.ReporteService;
import com.empresa.interfaces.dto.reporte.ReporteDistribucionCuotasDTO;
import com.empresa.interfaces.dto.reporte.ReportePresupuestoVsGastosDTO;
import com.empresa.interfaces.dto.reporte.ReporteResumenDeudasDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reportes")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'CLIENTE_PREMIUM', 'CLIENTE_ESTANDAR')")
@Tag(name = "Reportes y Analítica (ng2-charts)", description = "Endpoints optimizados para gráficos de toma de decisiones en Angular 19+ con Chart.js")
public class ReporteController {

    private final ReporteService reporteService;

    @Operation(summary = "Gastos acumulados vs. límite presupuestario", description = "Retorna labels, series y detalle por categoría y periodo (YYYY-MM) para gráficos comparativos.")
    @GetMapping("/presupuesto-vs-gastos")
    public ResponseEntity<ReportePresupuestoVsGastosDTO> obtenerPresupuestoVsGastos(
            @RequestParam(required = false) String periodo) {
        return ResponseEntity.ok(reporteService.obtenerPresupuestoVsGastos(periodo));
    }

    @Operation(summary = "Resumen de deudas (pagado vs. saldo pendiente)", description = "Retorna totales globales y series por cada deuda para gráficos apilados o de barras.")
    @GetMapping("/resumen-deudas")
    public ResponseEntity<ReporteResumenDeudasDTO> obtenerResumenDeudas() {
        return ResponseEntity.ok(reporteService.obtenerResumenDeudas());
    }

    @Operation(summary = "Distribución de cuotas por estado", description = "Retorna el conteo y monto agrupado de cuotas Pagado, Pendiente y Vencido para gráficos Pie/Doughnut.")
    @GetMapping("/distribucion-cuotas")
    public ResponseEntity<ReporteDistribucionCuotasDTO> obtenerDistribucionCuotas() {
        return ResponseEntity.ok(reporteService.obtenerDistribucionCuotas());
    }
}
