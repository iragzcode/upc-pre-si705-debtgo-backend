package com.empresa.application.services.impl;

import com.empresa.application.services.CatalogoService;
import com.empresa.domain.exception.ResourceNotFoundException;
import com.empresa.domain.model.DataCatalogo;
import com.empresa.domain.model.RecursoEducativo;
import com.empresa.infrastructure.repositories.*;
import com.empresa.infrastructure.security.AuthenticatedUserProvider;
import com.empresa.interfaces.dto.catalogo.*;
import com.empresa.interfaces.mappers.CatalogoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogoServiceImpl implements CatalogoService {

    private final CatalogoRepository catalogoRepository;
    private final DataCatalogoRepository dataCatalogoRepository;
    private final PaisRepository paisRepository;
    private final UbigeoRepository ubigeoRepository;
    private final RecursoEducativoRepository recursoEducativoRepository;
    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final CatalogoMapper catalogoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CatalogoResponseDTO> listarCatalogosActivos() {
        return catalogoRepository.findByEstadoIgnoreCase("Activo").stream()
                .map(catalogoMapper::toCatalogoDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DataCatalogoResponseDTO> listarItemsPorCatalogo(Integer idCatalogo) {
        if (!catalogoRepository.existsById(idCatalogo)) {
            throw new ResourceNotFoundException("Catálogo no encontrado con id: " + idCatalogo);
        }
        return dataCatalogoRepository.findActivosByCatalogoId(idCatalogo).stream()
                .map(catalogoMapper::toDataCatalogoDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaisResponseDTO> listarPaises() {
        return paisRepository.findAll().stream()
                .map(catalogoMapper::toPaisDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UbigeoResponseDTO> listarUbigeos(Integer idPais) {
        var lista = (idPais != null)
                ? ubigeoRepository.findByPais_IdPaisOrderByDepartamentoAscProvinciaAscDistritoAsc(idPais)
                : ubigeoRepository.findAll();
        return lista.stream()
                .map(catalogoMapper::toUbigeoDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecursoEducativoResponseDTO> listarRecursosEducativos(Integer idDataCatalogo) {
        return recursoEducativoRepository.findActivosWithFilters(idDataCatalogo).stream()
                .map(catalogoMapper::toRecursoDTO)
                .toList();
    }

    @Override
    @Transactional
    public RecursoEducativoResponseDTO crearRecursoEducativo(RecursoEducativoRequestDTO request) {
        DataCatalogo tipo = dataCatalogoRepository.findById(request.getIdDataCatalogo())
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de recurso no encontrado en data_catalogo: " + request.getIdDataCatalogo()));

        RecursoEducativo recurso = new RecursoEducativo();
        recurso.setTitulo(request.getTitulo().trim());
        recurso.setContenido(request.getContenido().trim());
        recurso.setUrl(request.getUrl().trim());
        recurso.setDataCatalogo(tipo);
        recurso.setEstado("Activo");
        recurso.setUsuarioCreado(authenticatedUserProvider.getCurrentUserId());

        return catalogoMapper.toRecursoDTO(recursoEducativoRepository.save(recurso));
    }

    @Override
    @Transactional
    public RecursoEducativoResponseDTO actualizarRecursoEducativo(Integer idRecurso, RecursoEducativoRequestDTO request) {
        RecursoEducativo recurso = recursoEducativoRepository.findById(idRecurso)
                .orElseThrow(() -> new ResourceNotFoundException("Recurso educativo no encontrado con id: " + idRecurso));

        DataCatalogo tipo = dataCatalogoRepository.findById(request.getIdDataCatalogo())
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de recurso no encontrado en data_catalogo: " + request.getIdDataCatalogo()));

        recurso.setTitulo(request.getTitulo().trim());
        recurso.setContenido(request.getContenido().trim());
        recurso.setUrl(request.getUrl().trim());
        recurso.setDataCatalogo(tipo);
        recurso.setUsuarioActualizado(authenticatedUserProvider.getCurrentUserId());

        return catalogoMapper.toRecursoDTO(recursoEducativoRepository.save(recurso));
    }

    @Override
    @Transactional
    public void eliminarRecursoEducativo(Integer idRecurso) {
        RecursoEducativo recurso = recursoEducativoRepository.findById(idRecurso)
                .orElseThrow(() -> new ResourceNotFoundException("Recurso educativo no encontrado con id: " + idRecurso));
        recurso.setEstado("Inactivo");
        recurso.setUsuarioActualizado(authenticatedUserProvider.getCurrentUserId());
        recursoEducativoRepository.save(recurso);
    }
}
