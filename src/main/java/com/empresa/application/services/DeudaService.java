package com.empresa.application.services;

import com.empresa.interfaces.dto.deuda.*;

import java.time.LocalDate;
import java.util.List;

public interface DeudaService {
    DeudaSimulacionResponseDTO simularCronograma(DeudaSimulacionRequestDTO request);
    DeudaResponseDTO registrarConCuotas(DeudaRequestDTO request);
    List<DeudaResponseDTO> listarConFiltros(String estado, LocalDate fechaInicio, LocalDate fechaFin);
    DeudaResponseDTO obtenerPorId(Integer idDeuda);
    DeudaResponseDTO actualizar(Integer idDeuda, DeudaRequestDTO request);
    void eliminar(Integer idDeuda);
    DeudaProyeccionResponseDTO proyectarPagoAnticipado(Integer idDeuda, DeudaProyeccionRequestDTO request);
    DeudaConsolidadaResponseDTO consolidarDeudas(ConsolidacionRequestDTO request);
    PlanPagoResponseDTO generarPlanPago(PlanPagoRequestDTO request);
    DeudaConsultaDniResponseDTO consultarPorDni(String dni, LocalDate fechaInicio, LocalDate fechaFin);
}
