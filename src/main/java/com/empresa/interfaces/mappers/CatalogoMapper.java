package com.empresa.interfaces.mappers;

import com.empresa.domain.model.*;
import com.empresa.interfaces.dto.catalogo.*;
import org.springframework.stereotype.Component;

@Component
public class CatalogoMapper {

    public PaisResponseDTO toPaisDTO(Pais pais) {
        return PaisResponseDTO.builder()
                .idPais(pais.getIdPais())
                .iso(pais.getIso())
                .nombre(pais.getNombre())
                .build();
    }

    public UbigeoResponseDTO toUbigeoDTO(Ubigeo ubigeo) {
        return UbigeoResponseDTO.builder()
                .idUbigeo(ubigeo.getIdUbigeo())
                .departamento(ubigeo.getDepartamento())
                .provincia(ubigeo.getProvincia())
                .distrito(ubigeo.getDistrito())
                .idPais(ubigeo.getPais() != null ? ubigeo.getPais().getIdPais() : null)
                .paisNombre(ubigeo.getPais() != null ? ubigeo.getPais().getNombre() : null)
                .build();
    }

    public CatalogoResponseDTO toCatalogoDTO(Catalogo catalogo) {
        return CatalogoResponseDTO.builder()
                .idCatalogo(catalogo.getIdCatalogo())
                .descripcion(catalogo.getDescripcion())
                .estado(catalogo.getEstado())
                .build();
    }

    public DataCatalogoResponseDTO toDataCatalogoDTO(DataCatalogo item) {
        return DataCatalogoResponseDTO.builder()
                .idDataCatalogo(item.getIdDataCatalogo())
                .descripcion(item.getDescripcion())
                .estado(item.getEstado())
                .idCatalogo(item.getCatalogo() != null ? item.getCatalogo().getIdCatalogo() : null)
                .catalogoDescripcion(item.getCatalogo() != null ? item.getCatalogo().getDescripcion() : null)
                .build();
    }

    public RecursoEducativoResponseDTO toRecursoDTO(RecursoEducativo recurso) {
        return RecursoEducativoResponseDTO.builder()
                .idRecurso(recurso.getIdRecurso())
                .titulo(recurso.getTitulo())
                .contenido(recurso.getContenido())
                .url(recurso.getUrl())
                .idDataCatalogo(recurso.getDataCatalogo() != null ? recurso.getDataCatalogo().getIdDataCatalogo() : null)
                .tipoRecurso(recurso.getDataCatalogo() != null ? recurso.getDataCatalogo().getDescripcion() : null)
                .estado(recurso.getEstado())
                .fechaCreacion(recurso.getFechaCreacion())
                .build();
    }
}
