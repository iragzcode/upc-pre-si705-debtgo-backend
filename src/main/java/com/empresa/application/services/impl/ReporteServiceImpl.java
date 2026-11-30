package com.empresa.application.services.impl;

import com.empresa.application.services.ReporteService;
import com.empresa.domain.model.CategoriaGasto;
import com.empresa.domain.model.Deuda;
import com.empresa.domain.model.Pago;
import com.empresa.infrastructure.repositories.CategoriaGastoRepository;
import com.empresa.infrastructure.repositories.DeudaRepository;
import com.empresa.infrastructure.repositories.GastoRepository;
import com.empresa.infrastructure.repositories.PagoRepository;
import com.empresa.infrastructure.security.AuthenticatedUserProvider;
import com.empresa.interfaces.dto.reporte.ReporteDistribucionCuotasDTO;
import com.empresa.interfaces.dto.reporte.ReportePresupuestoVsGastosDTO;
import com.empresa.interfaces.dto.reporte.ReporteResumenDeudasDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReporteServiceImpl implements ReporteService {

    private final CategoriaGastoRepository categoriaRepository;
    private final GastoRepository gastoRepository;
    private final DeudaRepository deudaRepository;
    private final PagoRepository pagoRepository;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    @Override
    @Transactional(readOnly = true)
    public ReportePresupuestoVsGastosDTO obtenerPresupuestoVsGastos(String periodo) {
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        String periodoEfectivo = (periodo != null && !periodo.isBlank())
                ? periodo.trim()
                : YearMonth.now().toString();

        List<CategoriaGasto> categorias = categoriaRepository.findActivasByUsuarioAndPeriodo(idUsuario, periodoEfectivo);

        YearMonth ym = YearMonth.parse(periodoEfectivo);
        LocalDate inicio = ym.atDay(1);
        LocalDate fin = ym.atEndOfMonth();

        List<String> labels = new ArrayList<>();
        List<BigDecimal> limites = new ArrayList<>();
        List<BigDecimal> acumulados = new ArrayList<>();
        List<ReportePresupuestoVsGastosDTO.ItemCategoriaDTO> detalle = new ArrayList<>();
        BigDecimal totalPresupuesto = BigDecimal.ZERO;
        BigDecimal totalGastado = BigDecimal.ZERO;

        for (CategoriaGasto cat : categorias) {
            BigDecimal gastado = gastoRepository.sumarConsumoPorCategoriaYRango(cat.getIdCategoria(), inicio, fin);
            BigDecimal limite = cat.getLimiteGasto();
            BigDecimal disponible = limite.subtract(gastado);
            BigDecimal porcentaje = limite.compareTo(BigDecimal.ZERO) > 0
                    ? gastado.multiply(BigDecimal.valueOf(100)).divide(limite, 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            labels.add(cat.getNombre());
            limites.add(limite);
            acumulados.add(gastado);
            totalPresupuesto = totalPresupuesto.add(limite);
            totalGastado = totalGastado.add(gastado);

            detalle.add(ReportePresupuestoVsGastosDTO.ItemCategoriaDTO.builder()
                    .idCategoria(cat.getIdCategoria())
                    .categoria(cat.getNombre())
                    .periodo(cat.getPeriodo())
                    .limiteGasto(limite)
                    .gastoAcumulado(gastado)
                    .presupuestoDisponible(disponible)
                    .porcentajeConsumido(porcentaje)
                    .build());
        }

        return ReportePresupuestoVsGastosDTO.builder()
                .periodo(periodoEfectivo)
                .labels(labels)
                .limitesPresupuesto(limites)
                .gastosAcumulados(acumulados)
                .totalPresupuestado(totalPresupuesto)
                .totalGastado(totalGastado)
                .detalle(detalle)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ReporteResumenDeudasDTO obtenerResumenDeudas() {
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        List<Deuda> deudas = deudaRepository.findAllByUsuarioId(idUsuario);

        List<String> labels = new ArrayList<>();
        List<BigDecimal> montosPagados = new ArrayList<>();
        List<BigDecimal> saldosPendientes = new ArrayList<>();
        List<ReporteResumenDeudasDTO.ItemDeudaDTO> items = new ArrayList<>();

        BigDecimal totalOriginal = BigDecimal.ZERO;
        BigDecimal totalPagado = BigDecimal.ZERO;
        BigDecimal totalSaldoPendiente = BigDecimal.ZERO;

        for (Deuda d : deudas) {
            if ("Consolidada".equalsIgnoreCase(d.getEstado())) {
                continue;
            }
            BigDecimal original = d.getMonto() != null ? d.getMonto() : BigDecimal.ZERO;
            BigDecimal pendiente = d.getSaldoPendiente() != null ? d.getSaldoPendiente() : BigDecimal.ZERO;
            BigDecimal pagado = original.subtract(pendiente).max(BigDecimal.ZERO);
            BigDecimal porcentaje = original.compareTo(BigDecimal.ZERO) > 0
                    ? pagado.multiply(BigDecimal.valueOf(100)).divide(original, 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            labels.add(d.getDescripcion());
            montosPagados.add(pagado);
            saldosPendientes.add(pendiente);

            totalOriginal = totalOriginal.add(original);
            totalPagado = totalPagado.add(pagado);
            totalSaldoPendiente = totalSaldoPendiente.add(pendiente);

            items.add(ReporteResumenDeudasDTO.ItemDeudaDTO.builder()
                    .idDeuda(d.getIdDeuda())
                    .descripcion(d.getDescripcion())
                    .tipoDeuda(d.getDataCatalogo() != null ? d.getDataCatalogo().getDescripcion() : null)
                    .montoOriginal(original)
                    .montoPagado(pagado)
                    .saldoPendiente(pendiente)
                    .estado(d.getEstado())
                    .porcentajePagado(porcentaje)
                    .build());
        }

        BigDecimal avanceGlobal = totalOriginal.compareTo(BigDecimal.ZERO) > 0
                ? totalPagado.multiply(BigDecimal.valueOf(100)).divide(totalOriginal, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return ReporteResumenDeudasDTO.builder()
                .labels(labels)
                .montosPagados(montosPagados)
                .saldosPendientes(saldosPendientes)
                .montoTotalOriginal(totalOriginal)
                .totalPagado(totalPagado)
                .saldoPendienteTotal(totalSaldoPendiente)
                .porcentajeAvanceGlobal(avanceGlobal)
                .deudas(items)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ReporteDistribucionCuotasDTO obtenerDistribucionCuotas() {
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        List<Pago> pagos = pagoRepository.findAllByUsuarioId(idUsuario);
        LocalDate hoy = LocalDate.now();

        long pagadas = 0;
        long pendientes = 0;
        long vencidas = 0;
        BigDecimal montoPagado = BigDecimal.ZERO;
        BigDecimal montoPendiente = BigDecimal.ZERO;
        BigDecimal montoVencido = BigDecimal.ZERO;

        for (Pago p : pagos) {
            if ("Pagado".equalsIgnoreCase(p.getEstado())) {
                pagadas++;
                montoPagado = montoPagado.add(p.getMonto());
            } else if (p.getFechaVencimiento() != null && p.getFechaVencimiento().isBefore(hoy)) {
                vencidas++;
                montoVencido = montoVencido.add(p.getMonto());
            } else {
                pendientes++;
                montoPendiente = montoPendiente.add(p.getMonto());
            }
        }

        return ReporteDistribucionCuotasDTO.builder()
                .labels(List.of("Pagado", "Pendiente", "Vencido"))
                .cantidades(List.of(pagadas, pendientes, vencidas))
                .montos(List.of(montoPagado, montoPendiente, montoVencido))
                .totalCuotas(pagadas + pendientes + vencidas)
                .cuotasPagadas(pagadas)
                .cuotasPendientes(pendientes)
                .cuotasVencidas(vencidas)
                .montoPagado(montoPagado)
                .montoPendiente(montoPendiente)
                .montoVencido(montoVencido)
                .build();
    }
}
