package com.empresa.application.services;

import com.empresa.interfaces.dto.pago.PagoEjecucionResponseDTO;
import com.empresa.interfaces.dto.pago.PagoResponseDTO;

import java.time.LocalDate;
import java.util.List;

public interface PagoService {
    List<PagoResponseDTO> listarPorDeuda(Integer idDeuda, String estado);
    List<PagoResponseDTO> listarConFiltros(String estado, LocalDate fechaInicio, LocalDate fechaFin);
    PagoEjecucionResponseDTO pagarCuota(Integer idPago);
}
