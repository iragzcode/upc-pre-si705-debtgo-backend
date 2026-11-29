package com.empresa.application.services.impl;

import com.empresa.application.services.AlertaPresupuestoService;
import com.empresa.domain.exception.ForbiddenAccessException;
import com.empresa.domain.exception.ResourceNotFoundException;
import com.empresa.domain.model.AlertaPresupuesto;
import com.empresa.domain.model.CategoriaGasto;
import com.empresa.infrastructure.repositories.AlertaPresupuestoRepository;
import com.empresa.infrastructure.repositories.CategoriaGastoRepository;
import com.empresa.infrastructure.repositories.GastoRepository;
import com.empresa.infrastructure.security.AuthenticatedUserProvider;
import com.empresa.interfaces.dto.alerta.AlertaPresupuestoResponseDTO;
import com.empresa.interfaces.dto.alerta.AlertaUmbralRequestDTO;
import com.empresa.interfaces.mappers.GastoAlertaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AlertaPresupuestoServiceImpl implements AlertaPresupuestoService {

    private static final int DEFAULT_UMBRAL = 80;

    private final AlertaPresupuestoRepository alertaRepository;
    private final CategoriaGastoRepository categoriaRepository;
    private final GastoRepository gastoRepository;
    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final GastoAlertaMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<AlertaPresupuestoResponseDTO> listarPorUsuarioAutenticado(boolean soloNoLeidas, String nivel) {
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        String nivelFiltro = (nivel != null && !nivel.isBlank()) ? nivel.trim() : null;

        return alertaRepository.findByUsuarioWithFilters(idUsuario, soloNoLeidas, nivelFiltro).stream()
                .map(mapper::toAlertaResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public AlertaPresupuestoResponseDTO configurarUmbral(Integer idCategoria, AlertaUmbralRequestDTO request) {
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        CategoriaGasto categoria = categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id: " + idCategoria));

        if (!categoria.getUsuario().getIdUsuario().equals(idUsuario)) {
            throw new ForbiddenAccessException("No tiene permisos para configurar alertas en esta categoría");
        }

        BigDecimal acumulado = calcularAcumuladoPeriodo(categoria);

        AlertaPresupuesto alertaConfig = alertaRepository
                .findTopByCategoria_IdCategoriaAndUsuario_IdUsuarioAndNivelIgnoreCaseAndEstadoIgnoreCaseOrderByFechaAlertaDesc(
                        idCategoria, idUsuario, "Normal", "Activo")
                .orElseGet(AlertaPresupuesto::new);

        alertaConfig.setUmbralPorcentaje(request.getUmbralPorcentaje());
        alertaConfig.setCategoria(categoria);
        alertaConfig.setUsuario(categoria.getUsuario());
        alertaConfig.setNivel("Normal");
        alertaConfig.setLeida(true);
        alertaConfig.setEstado("Activo");
        alertaConfig.setFechaAlerta(LocalDateTime.now());
        alertaConfig.setMensaje(String.format(Locale.US,
                "Umbral preventivo configurado al %d%% para %s (S/ %.2f consumidos).",
                request.getUmbralPorcentaje(), categoria.getNombre(), acumulado));

        AlertaPresupuesto guardada = alertaRepository.save(alertaConfig);
        evaluarYGenerarAlertaSiAplica(idCategoria);

        return mapper.toAlertaResponseDTO(guardada);
    }

    @Override
    @Transactional
    public void marcarComoLeida(Integer idAlerta) {
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        AlertaPresupuesto alerta = alertaRepository.findWithDetailsByIdAlerta(idAlerta)
                .orElseThrow(() -> new ResourceNotFoundException("Alerta no encontrada con id: " + idAlerta));

        if (!alerta.getUsuario().getIdUsuario().equals(idUsuario) && !authenticatedUserProvider.isAdmin()) {
            throw new ForbiddenAccessException("No tiene permisos para modificar esta alerta");
        }

        alerta.setLeida(true);
        alertaRepository.save(alerta);
    }

    @Override
    @Transactional
    public void evaluarYGenerarAlertaSiAplica(Integer idCategoria) {
        CategoriaGasto categoria = categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id: " + idCategoria));

        BigDecimal limite = categoria.getLimiteGasto();
        if (limite == null || limite.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        BigDecimal acumulado = calcularAcumuladoPeriodo(categoria);
        BigDecimal porcentaje = acumulado.multiply(BigDecimal.valueOf(100))
                .divide(limite, 1, RoundingMode.HALF_UP);

        Integer idUsuario = categoria.getUsuario().getIdUsuario();
        int umbral = obtenerUmbralConfigurado(idCategoria, idUsuario);

        if (porcentaje.compareTo(BigDecimal.valueOf(umbral)) < 0) {
            return;
        }

        boolean esCritico = porcentaje.compareTo(BigDecimal.valueOf(100)) >= 0;
        String nivel = esCritico ? "Crítico" : "Advertencia";
        String mensaje = esCritico
                ? String.format(Locale.US,
                "Has superado tu presupuesto en %s: %.1f%% (S/ %.2f de S/ %.2f).",
                categoria.getNombre(), porcentaje, acumulado, limite)
                : String.format(Locale.US,
                "Has alcanzado el %.1f%% (S/ %.2f de S/ %.2f) de tu presupuesto en %s.",
                porcentaje, acumulado, limite, categoria.getNombre());

        if (mensaje.length() > 255) {
            mensaje = mensaje.substring(0, 255);
        }

        AlertaPresupuesto alerta = new AlertaPresupuesto();
        alerta.setUmbralPorcentaje(umbral);
        alerta.setMensaje(mensaje);
        alerta.setNivel(nivel);
        alerta.setLeida(false);
        alerta.setFechaAlerta(LocalDateTime.now());
        alerta.setCategoria(categoria);
        alerta.setUsuario(categoria.getUsuario());
        alerta.setEstado("Activo");

        alertaRepository.save(alerta);
    }

    @Override
    @Transactional(readOnly = true)
    public Integer obtenerUmbralConfigurado(Integer idCategoria, Integer idUsuario) {
        return alertaRepository
                .findTopByCategoria_IdCategoriaAndUsuario_IdUsuarioAndEstadoIgnoreCaseOrderByFechaAlertaDesc(
                        idCategoria, idUsuario, "Activo")
                .map(AlertaPresupuesto::getUmbralPorcentaje)
                .orElse(DEFAULT_UMBRAL);
    }

    private BigDecimal calcularAcumuladoPeriodo(CategoriaGasto categoria) {
        YearMonth ym = YearMonth.parse(categoria.getPeriodo());
        LocalDate inicio = ym.atDay(1);
        LocalDate fin = ym.atEndOfMonth();
        return gastoRepository.sumarConsumoPorCategoriaYRango(categoria.getIdCategoria(), inicio, fin);
    }
}
