package com.empresa.application.services.impl;

import com.empresa.application.services.AlertaPresupuestoService;
import com.empresa.application.services.CategoriaGastoService;
import com.empresa.domain.exception.BusinessRuleException;
import com.empresa.domain.exception.ForbiddenAccessException;
import com.empresa.domain.exception.ResourceNotFoundException;
import com.empresa.domain.model.AlertaPresupuesto;
import com.empresa.domain.model.CategoriaGasto;
import com.empresa.domain.model.Usuario;
import com.empresa.infrastructure.repositories.AlertaPresupuestoRepository;
import com.empresa.infrastructure.repositories.CategoriaGastoRepository;
import com.empresa.infrastructure.repositories.GastoRepository;
import com.empresa.infrastructure.security.AuthenticatedUserProvider;
import com.empresa.interfaces.dto.categoria.CategoriaGastoRequestDTO;
import com.empresa.interfaces.dto.categoria.CategoriaGastoResponseDTO;
import com.empresa.interfaces.mappers.CategoriaGastoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaGastoServiceImpl implements CategoriaGastoService {

    private static final int DEFAULT_UMBRAL_PORCENTAJE = 80;

    private final CategoriaGastoRepository categoriaGastoRepository;
    private final GastoRepository gastoRepository;
    private final AlertaPresupuestoRepository alertaPresupuestoRepository;
    private final AlertaPresupuestoService alertaPresupuestoService;
    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final CategoriaGastoMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaGastoResponseDTO> listarPorUsuarioAutenticado(String periodo) {
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        String periodoFiltro = (periodo != null && !periodo.isBlank()) ? periodo.trim() : null;

        return categoriaGastoRepository.findActivasByUsuarioAndPeriodo(idUsuario, periodoFiltro).stream()
                .map(cat -> buildResponse(cat, idUsuario))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoriaGastoResponseDTO obtenerPorId(Integer idCategoria) {
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        CategoriaGasto categoria = findAndVerifyOwnership(idCategoria, idUsuario);
        return buildResponse(categoria, idUsuario);
    }

    @Override
    @Transactional
    public CategoriaGastoResponseDTO crear(CategoriaGastoRequestDTO request) {
        Usuario usuario = authenticatedUserProvider.getCurrentUser();
        String nombre = request.getNombre().trim();
        String periodo = request.getPeriodo().trim();

        boolean duplicada = categoriaGastoRepository
                .existsByNombreIgnoreCaseAndPeriodoAndUsuario_IdUsuarioAndEstadoIgnoreCase(
                        nombre, periodo, usuario.getIdUsuario(), "Activo");
        if (duplicada) {
            throw new BusinessRuleException("Ya existe una categoría activa llamada '" + nombre + "' para el periodo " + periodo);
        }

        CategoriaGasto categoria = new CategoriaGasto();
        categoria.setNombre(nombre);
        categoria.setLimiteGasto(request.getLimiteGasto());
        categoria.setPeriodo(periodo);
        categoria.setEstado("Activo");
        categoria.setUsuario(usuario);
        categoria.setUsuarioCreado(usuario.getIdUsuario());

        CategoriaGasto guardada = categoriaGastoRepository.save(categoria);

        int umbral = request.getUmbralPorcentaje() != null ? request.getUmbralPorcentaje() : DEFAULT_UMBRAL_PORCENTAJE;
        registrarUmbralInicial(guardada, usuario, umbral);

        return mapper.toResponseDTO(guardada, BigDecimal.ZERO, umbral);
    }

    @Override
    @Transactional
    public CategoriaGastoResponseDTO actualizar(Integer idCategoria, CategoriaGastoRequestDTO request) {
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        CategoriaGasto existente = findAndVerifyOwnership(idCategoria, idUsuario);

        String nombre = request.getNombre().trim();
        String periodo = request.getPeriodo().trim();

        boolean duplicada = categoriaGastoRepository
                .existsByNombreIgnoreCaseAndPeriodoAndUsuario_IdUsuarioAndEstadoIgnoreCaseAndIdCategoriaNot(
                        nombre, periodo, idUsuario, "Activo", idCategoria);
        if (duplicada) {
            throw new BusinessRuleException("Ya existe otra categoría activa llamada '" + nombre + "' para el periodo " + periodo);
        }

        existente.setNombre(nombre);
        existente.setLimiteGasto(request.getLimiteGasto());
        existente.setPeriodo(periodo);
        existente.setUsuarioActualizado(idUsuario);

        CategoriaGasto actualizada = categoriaGastoRepository.save(existente);

        if (request.getUmbralPorcentaje() != null) {
            var config = new com.empresa.interfaces.dto.alerta.AlertaUmbralRequestDTO(request.getUmbralPorcentaje());
            alertaPresupuestoService.configurarUmbral(actualizada.getIdCategoria(), config);
        } else {
            alertaPresupuestoService.evaluarYGenerarAlertaSiAplica(actualizada.getIdCategoria());
        }

        return buildResponse(actualizada, idUsuario);
    }

    @Override
    @Transactional
    public void eliminar(Integer idCategoria) {
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        CategoriaGasto categoria = findAndVerifyOwnership(idCategoria, idUsuario);

        if (gastoRepository.existsByCategoria_IdCategoriaAndEstadoIgnoreCase(idCategoria, "Activo")) {
            throw new IllegalStateException("No se puede eliminar la categoría porque tiene gastos activos asociados");
        }

        categoriaGastoRepository.delete(categoria);
    }

    private CategoriaGasto findAndVerifyOwnership(Integer idCategoria, Integer idUsuario) {
        CategoriaGasto categoria = categoriaGastoRepository.findById(idCategoria)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría de gasto no encontrada con id: " + idCategoria));

        if (!categoria.getUsuario().getIdUsuario().equals(idUsuario) && !authenticatedUserProvider.isAdmin()) {
            throw new ForbiddenAccessException("No tiene permisos sobre esta categoría de gasto");
        }
        return categoria;
    }

    private CategoriaGastoResponseDTO buildResponse(CategoriaGasto categoria, Integer idUsuario) {
        YearMonth ym = YearMonth.parse(categoria.getPeriodo());
        LocalDate inicio = ym.atDay(1);
        LocalDate fin = ym.atEndOfMonth();
        BigDecimal acumulado = gastoRepository.sumarConsumoPorCategoriaYRango(categoria.getIdCategoria(), inicio, fin);
        Integer umbral = alertaPresupuestoService.obtenerUmbralConfigurado(categoria.getIdCategoria(), idUsuario);
        return mapper.toResponseDTO(categoria, acumulado, umbral);
    }

    private void registrarUmbralInicial(CategoriaGasto categoria, Usuario usuario, int umbral) {
        AlertaPresupuesto alertaConfig = new AlertaPresupuesto();
        alertaConfig.setUmbralPorcentaje(umbral);
        alertaConfig.setNivel("Normal");
        alertaConfig.setLeida(true);
        alertaConfig.setFechaAlerta(LocalDateTime.now());
        alertaConfig.setCategoria(categoria);
        alertaConfig.setUsuario(usuario);
        alertaConfig.setEstado("Activo");
        alertaConfig.setMensaje(String.format("Umbral preventivo configurado al %d%% para %s (S/ 0.00 consumidos).",
                umbral, categoria.getNombre()));
        alertaPresupuestoRepository.save(alertaConfig);
    }
}
