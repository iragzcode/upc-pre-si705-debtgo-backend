package com.empresa.application.services;

import com.empresa.interfaces.dto.categoria.CategoriaGastoRequestDTO;
import com.empresa.interfaces.dto.categoria.CategoriaGastoResponseDTO;

import java.util.List;

public interface CategoriaGastoService {
    List<CategoriaGastoResponseDTO> listarPorUsuarioAutenticado(String periodo);
    CategoriaGastoResponseDTO obtenerPorId(Integer idCategoria);
    CategoriaGastoResponseDTO crear(CategoriaGastoRequestDTO request);
    CategoriaGastoResponseDTO actualizar(Integer idCategoria, CategoriaGastoRequestDTO request);
    void eliminar(Integer idCategoria);
}
