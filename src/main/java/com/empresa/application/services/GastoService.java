package com.empresa.application.services;

import com.empresa.interfaces.dto.gasto.GastoRequestDTO;
import com.empresa.interfaces.dto.gasto.GastoResponseDTO;

import java.time.LocalDate;
import java.util.List;

public interface GastoService {
    List<GastoResponseDTO> listarConFiltros(Integer idCategoria, String periodo, LocalDate fechaInicio, LocalDate fechaFin);
    GastoResponseDTO obtenerPorId(Integer idGasto);
    GastoResponseDTO registrar(GastoRequestDTO request);
    GastoResponseDTO actualizar(Integer idGasto, GastoRequestDTO request);
    void eliminar(Integer idGasto);
}
