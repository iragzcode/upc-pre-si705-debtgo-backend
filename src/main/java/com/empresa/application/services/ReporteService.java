package com.empresa.application.services;

import com.empresa.interfaces.dto.reporte.ReporteDistribucionCuotasDTO;
import com.empresa.interfaces.dto.reporte.ReportePresupuestoVsGastosDTO;
import com.empresa.interfaces.dto.reporte.ReporteResumenDeudasDTO;

public interface ReporteService {
    ReportePresupuestoVsGastosDTO obtenerPresupuestoVsGastos(String periodo);
    ReporteResumenDeudasDTO obtenerResumenDeudas();
    ReporteDistribucionCuotasDTO obtenerDistribucionCuotas();
}
