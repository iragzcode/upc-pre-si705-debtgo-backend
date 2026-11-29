package com.empresa.application.services;

import com.empresa.interfaces.dto.catalogo.*;

import java.util.List;

public interface CatalogoService {
    List<CatalogoResponseDTO> listarCatalogosActivos();
    List<DataCatalogoResponseDTO> listarItemsPorCatalogo(Integer idCatalogo);
    List<PaisResponseDTO> listarPaises();
    List<UbigeoResponseDTO> listarUbigeos(Integer idPais);
    List<RecursoEducativoResponseDTO> listarRecursosEducativos(Integer idDataCatalogo);
    RecursoEducativoResponseDTO crearRecursoEducativo(RecursoEducativoRequestDTO request);
    RecursoEducativoResponseDTO actualizarRecursoEducativo(Integer idRecurso, RecursoEducativoRequestDTO request);
    void eliminarRecursoEducativo(Integer idRecurso);
}
