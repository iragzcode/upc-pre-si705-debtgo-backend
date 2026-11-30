package com.empresa.application.services.impl;

import com.empresa.application.services.AlertaPresupuestoService;
import com.empresa.application.services.GastoService;
import com.empresa.domain.exception.BusinessRuleException;
import com.empresa.domain.exception.ForbiddenAccessException;
import com.empresa.domain.exception.ResourceNotFoundException;
import com.empresa.domain.model.AlertaPresupuesto;
import com.empresa.domain.model.CategoriaGasto;
import com.empresa.domain.model.Gasto;
import com.empresa.infrastructure.repositories.AlertaPresupuestoRepository;
import com.empresa.infrastructure.repositories.CategoriaGastoRepository;
import com.empresa.infrastructure.repositories.GastoRepository;
import com.empresa.infrastructure.security.AuthenticatedUserProvider;
import com.empresa.interfaces.dto.gasto.GastoRequestDTO;
import com.empresa.interfaces.dto.gasto.GastoResponseDTO;
import com.empresa.interfaces.mappers.GastoAlertaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GastoServiceImpl implements GastoService {

    private final GastoRepository gastoRepository;
    private final CategoriaGastoRepository categoriaRepository;
    private final AlertaPresupuestoRepository alertaRepository;
    private final AlertaPresupuestoService alertaService;
    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final GastoAlertaMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<GastoResponseDTO> listarConFiltros(
            Integer idCategoria,
            String periodo,
            LocalDate fechaInicio,
            LocalDate fechaFin
    ) {
        if (fechaInicio != null && fechaFin != null && fechaInicio.isAfter(fechaFin)) {
            throw new BusinessRuleException("La fecha de inicio no puede ser posterior a la fecha fin");
        }

        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        String periodoFiltro = (periodo != null && !periodo.isBlank()) ? periodo.trim() : null;

        Specification<Gasto> spec = (root, query, cb) -> cb.and(
                cb.equal(root.get("categoria").get("usuario").get("idUsuario"), idUsuario),
                cb.equal(cb.lower(root.get("estado")), "activo")
        );

        if (idCategoria != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("categoria").get("idCategoria"), idCategoria));
        }
        if (periodoFiltro != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("categoria").get("periodo"), periodoFiltro));
        }
        if (fechaInicio != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("fechaGasto"), fechaInicio));
        }
        if (fechaFin != null) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get("fechaGasto"), fechaFin));
        }

        return gastoRepository.findAll(spec, Sort.by(Sort.Order.desc("fechaGasto"), Sort.Order.desc("idGasto")))
                .stream()
                .map(g -> mapper.toGastoResponseDTO(g, null, false, null))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public GastoResponseDTO obtenerPorId(Integer idGasto) {
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        Gasto gasto = findAndVerifyOwnership(idGasto, idUsuario);
        BigDecimal acumulado = sumarPeriodo(gasto.getCategoria());
        return mapper.toGastoResponseDTO(gasto, acumulado, false, null);
    }

    @Override
    @Transactional
    public GastoResponseDTO registrar(GastoRequestDTO request) {
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        CategoriaGasto categoria = findCategoriaAndVerifyOwnership(request.getIdCategoria(), idUsuario);
        validarFechaDentroDePeriodo(request.getFechaGasto(), categoria.getPeriodo());

        Gasto gasto = new Gasto();
        gasto.setDescripcion(request.getDescripcion().trim());
        gasto.setMonto(request.getMonto());
        gasto.setFechaGasto(request.getFechaGasto());
        gasto.setCategoria(categoria);
        gasto.setEstado("Activo");
        gasto.setUsuarioCreado(idUsuario);

        Gasto guardado = gastoRepository.save(gasto);

        return evaluarAlertaYConstruirRespuesta(guardado, categoria, idUsuario);
    }

    @Override
    @Transactional
    public GastoResponseDTO actualizar(Integer idGasto, GastoRequestDTO request) {
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        Gasto existente = findAndVerifyOwnership(idGasto, idUsuario);
        CategoriaGasto categoria = findCategoriaAndVerifyOwnership(request.getIdCategoria(), idUsuario);
        validarFechaDentroDePeriodo(request.getFechaGasto(), categoria.getPeriodo());

        existente.setDescripcion(request.getDescripcion().trim());
        existente.setMonto(request.getMonto());
        existente.setFechaGasto(request.getFechaGasto());
        existente.setCategoria(categoria);
        existente.setUsuarioActualizado(idUsuario);

        Gasto actualizado = gastoRepository.save(existente);

        return evaluarAlertaYConstruirRespuesta(actualizado, categoria, idUsuario);
    }

    @Override
    @Transactional
    public void eliminar(Integer idGasto) {
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        Gasto existente = findAndVerifyOwnership(idGasto, idUsuario);
        gastoRepository.delete(existente);
    }

    private GastoResponseDTO evaluarAlertaYConstruirRespuesta(Gasto gasto, CategoriaGasto categoria, Integer idUsuario) {
        alertaService.evaluarYGenerarAlertaSiAplica(categoria.getIdCategoria());
        BigDecimal totalAcumulado = sumarPeriodo(categoria);

        var ultimaAlerta = alertaRepository
                .findTopByCategoria_IdCategoriaAndUsuario_IdUsuarioAndEstadoIgnoreCaseOrderByFechaAlertaDesc(
                        categoria.getIdCategoria(), idUsuario, "Activo");

        boolean alertaDisparada = ultimaAlerta
                .map(a -> "Advertencia".equalsIgnoreCase(a.getNivel()) || "Crítico".equalsIgnoreCase(a.getNivel()))
                .orElse(false);
        String mensajeAlerta = alertaDisparada ? ultimaAlerta.map(AlertaPresupuesto::getMensaje).orElse(null) : null;

        return mapper.toGastoResponseDTO(gasto, totalAcumulado, alertaDisparada, mensajeAlerta);
    }

    private Gasto findAndVerifyOwnership(Integer idGasto, Integer idUsuario) {
        Gasto gasto = gastoRepository.findWithCategoriaByIdGasto(idGasto)
                .orElseThrow(() -> new ResourceNotFoundException("Gasto no encontrado con id: " + idGasto));

        if (!gasto.getCategoria().getUsuario().getIdUsuario().equals(idUsuario) && !authenticatedUserProvider.isAdmin()) {
            throw new ForbiddenAccessException("No tiene permisos sobre este gasto");
        }
        return gasto;
    }

    private CategoriaGasto findCategoriaAndVerifyOwnership(Integer idCategoria, Integer idUsuario) {
        CategoriaGasto categoria = categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id: " + idCategoria));

        if (!categoria.getUsuario().getIdUsuario().equals(idUsuario)) {
            throw new ForbiddenAccessException("La categoría seleccionada no pertenece al usuario autenticado");
        }
        if (!"Activo".equalsIgnoreCase(categoria.getEstado())) {
            throw new BusinessRuleException("La categoría seleccionada no está activa");
        }
        return categoria;
    }

    private void validarFechaDentroDePeriodo(LocalDate fechaGasto, String periodo) {
        String periodoGasto = YearMonth.from(fechaGasto).toString();
        if (!periodoGasto.equals(periodo)) {
            throw new BusinessRuleException(
                    "La fecha del gasto (" + fechaGasto + ") debe corresponder al periodo de la categoría (" + periodo + ")");
        }
    }

    private BigDecimal sumarPeriodo(CategoriaGasto categoria) {
        YearMonth ym = YearMonth.parse(categoria.getPeriodo());
        return gastoRepository.sumarConsumoPorCategoriaYRango(categoria.getIdCategoria(), ym.atDay(1), ym.atEndOfMonth());
    }
}
