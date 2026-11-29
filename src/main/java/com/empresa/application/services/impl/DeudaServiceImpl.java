package com.empresa.application.services.impl;

import com.empresa.application.services.DeudaService;
import com.empresa.domain.exception.BusinessRuleException;
import com.empresa.domain.exception.ForbiddenAccessException;
import com.empresa.domain.exception.ResourceNotFoundException;
import com.empresa.domain.model.DataCatalogo;
import com.empresa.domain.model.Deuda;
import com.empresa.domain.model.Pago;
import com.empresa.domain.model.Usuario;
import com.empresa.infrastructure.repositories.DataCatalogoRepository;
import com.empresa.infrastructure.repositories.DeudaRepository;
import com.empresa.infrastructure.repositories.PagoRepository;
import com.empresa.infrastructure.security.AuthenticatedUserProvider;
import com.empresa.interfaces.dto.deuda.*;
import com.empresa.interfaces.mappers.DeudaPagoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeudaServiceImpl implements DeudaService {

    private final DeudaRepository deudaRepository;
    private final PagoRepository pagoRepository;
    private final DataCatalogoRepository dataCatalogoRepository;
    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final DeudaPagoMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public DeudaSimulacionResponseDTO simularCronograma(DeudaSimulacionRequestDTO request) {
        LocalDate fechaBase = request.getFechaInicio() != null ? request.getFechaInicio() : LocalDate.now();
        List<CuotaSimuladaDTO> cronograma = generarCronogramaFrances(
                request.getMonto(), request.getTasaInteres(), request.getCuotas(), fechaBase, "Simulación");

        BigDecimal totalAPagar = cronograma.stream()
                .map(CuotaSimuladaDTO::getMontoCuota)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalIntereses = cronograma.stream()
                .map(CuotaSimuladaDTO::getInteres)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal cuotaReferencial = cronograma.isEmpty() ? BigDecimal.ZERO : cronograma.get(0).getMontoCuota();

        return DeudaSimulacionResponseDTO.builder()
                .monto(request.getMonto())
                .cuotas(request.getCuotas())
                .tasaInteres(request.getTasaInteres())
                .cuotaMensual(cuotaReferencial)
                .totalIntereses(totalIntereses)
                .totalAPagar(totalAPagar)
                .cronograma(cronograma)
                .build();
    }

    @Override
    @Transactional
    public DeudaResponseDTO registrarConCuotas(DeudaRequestDTO request) {
        Usuario usuario = authenticatedUserProvider.getCurrentUser();
        DataCatalogo tipoDeuda = dataCatalogoRepository.findById(request.getIdDataCatalogo())
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de deuda no encontrado en data_catalogo: " + request.getIdDataCatalogo()));

        Deuda deuda = new Deuda();
        deuda.setDescripcion(request.getDescripcion().trim());
        deuda.setMonto(request.getMonto());
        deuda.setSaldoPendiente(request.getMonto());
        deuda.setCuotas(request.getCuotas());
        deuda.setTasaInteres(request.getTasaInteres());
        deuda.setFechaInicio(request.getFechaInicio());
        deuda.setFechaVencimiento(request.getFechaInicio().plusMonths(request.getCuotas()));
        deuda.setEstado("Activo");
        deuda.setUsuario(usuario);
        deuda.setDataCatalogo(tipoDeuda);
        deuda.setUsuarioCreado(usuario.getIdUsuario());

        Deuda guardada = deudaRepository.save(deuda);

        List<CuotaSimuladaDTO> cronograma = generarCronogramaFrances(
                guardada.getMonto(), guardada.getTasaInteres(), guardada.getCuotas(), guardada.getFechaInicio(), "Pendiente");

        List<Pago> pagos = cronograma.stream().map(c -> {
            Pago p = new Pago();
            p.setNumeroCuota(c.getNumeroCuota());
            p.setMonto(c.getMontoCuota());
            p.setFechaVencimiento(c.getFechaVencimiento());
            p.setFechaPago(null);
            p.setEstado("Pendiente");
            p.setDeuda(guardada);
            p.setUsuarioCreado(usuario.getIdUsuario());
            return p;
        }).toList();

        pagoRepository.saveAll(pagos);

        return mapper.toDeudaResponseDTO(guardada, 0L, (long) pagos.size());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeudaResponseDTO> listarConFiltros(String estado, LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio != null && fechaFin != null && fechaInicio.isAfter(fechaFin)) {
            throw new BusinessRuleException("La fecha de inicio no puede ser posterior a la fecha fin");
        }
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        String estadoFiltro = (estado != null && !estado.isBlank()) ? estado.trim() : null;

        return deudaRepository.findByUsuarioWithFilters(idUsuario, estadoFiltro, fechaInicio, fechaFin)
                .stream()
                .map(this::mapearDeudaConConteo)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeudaResponseDTO obtenerPorId(Integer idDeuda) {
        Deuda deuda = findAndVerifyOwnership(idDeuda);
        return mapearDeudaConConteo(deuda);
    }

    @Override
    @Transactional
    public DeudaResponseDTO actualizar(Integer idDeuda, DeudaRequestDTO request) {
        Deuda existente = findAndVerifyOwnership(idDeuda);
        DataCatalogo tipoDeuda = dataCatalogoRepository.findById(request.getIdDataCatalogo())
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de deuda no encontrado: " + request.getIdDataCatalogo()));

        existente.setDescripcion(request.getDescripcion().trim());
        existente.setDataCatalogo(tipoDeuda);
        existente.setUsuarioActualizado(authenticatedUserProvider.getCurrentUserId());

        long pagadas = pagoRepository.countByDeuda_IdDeudaAndEstadoIgnoreCase(idDeuda, "Pagado");
        if (pagadas == 0) {
            existente.setMonto(request.getMonto());
            existente.setSaldoPendiente(request.getMonto());
            existente.setCuotas(request.getCuotas());
            existente.setTasaInteres(request.getTasaInteres());
            existente.setFechaInicio(request.getFechaInicio());
            existente.setFechaVencimiento(request.getFechaInicio().plusMonths(request.getCuotas()));
        }

        Deuda actualizada = deudaRepository.save(existente);
        return mapearDeudaConConteo(actualizada);
    }

    @Override
    @Transactional
    public void eliminar(Integer idDeuda) {
        Deuda deuda = findAndVerifyOwnership(idDeuda);
        long pagadas = pagoRepository.countByDeuda_IdDeudaAndEstadoIgnoreCase(idDeuda, "Pagado");
        if (pagadas > 0) {
            throw new IllegalStateException("No se puede eliminar una deuda que ya registra cuotas pagadas");
        }
        deudaRepository.delete(deuda);
    }

    @Override
    @Transactional(readOnly = true)
    public DeudaProyeccionResponseDTO proyectarPagoAnticipado(Integer idDeuda, DeudaProyeccionRequestDTO request) {
        Deuda deuda = findAndVerifyOwnership(idDeuda);

        if (!"Activo".equalsIgnoreCase(deuda.getEstado()) || deuda.getSaldoPendiente().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("La deuda ya se encuentra pagada o no está activa para proyección");
        }

        BigDecimal saldoActualBase = deuda.getSaldoPendiente();
        int cuotasPendientes = (int) pagoRepository.countByDeuda_IdDeudaAndEstadoIgnoreCase(idDeuda, "Pendiente");
        if (cuotasPendientes <= 0) {
            cuotasPendientes = Math.max(1, deuda.getCuotas());
        }

        BigDecimal tasaAnual = deuda.getTasaInteres();
        List<CuotaSimuladaDTO> cronogramaBase = generarCronogramaFrances(
                saldoActualBase, tasaAnual, cuotasPendientes, LocalDate.now(), "Actual");

        BigDecimal cuotaBase = cronogramaBase.get(0).getMontoCuota();
        BigDecimal interesesActuales = cronogramaBase.stream()
                .map(CuotaSimuladaDTO::getInteres)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal abonoInicial = request.getAbonoExtraordinarioInicial() != null
                ? request.getAbonoExtraordinarioInicial()
                : BigDecimal.ZERO;
        BigDecimal abonoMensual = request.getAbonoAdicionalMensual();

        if (abonoInicial.compareTo(BigDecimal.ZERO) == 0 && abonoMensual.compareTo(BigDecimal.ZERO) == 0) {
            throw new BusinessRuleException("Debe ingresar un abono adicional mensual o extraordinario mayor a cero");
        }

        BigDecimal cuotaConAbono = cuotaBase.add(abonoMensual);
        BigDecimal tasaMensual = calcularTasaMensual(tasaAnual);
        BigDecimal saldo = saldoActualBase.subtract(abonoInicial).max(BigDecimal.ZERO);

        List<CuotaSimuladaDTO> cronogramaProyectado = new ArrayList<>();
        BigDecimal interesesProyectados = BigDecimal.ZERO;
        int mes = 0;

        while (saldo.compareTo(BigDecimal.ZERO) > 0 && mes < 600) {
            mes++;
            BigDecimal interesMes = saldo.multiply(tasaMensual).setScale(2, RoundingMode.HALF_UP);
            BigDecimal pagoTotalMes = cuotaConAbono;
            BigDecimal amortizacionCapital = pagoTotalMes.subtract(interesMes);

            if (amortizacionCapital.compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessRuleException("El pago mensual no cubre los intereses generados");
            }

            if (amortizacionCapital.compareTo(saldo) >= 0) {
                amortizacionCapital = saldo;
                pagoTotalMes = amortizacionCapital.add(interesMes);
                saldo = BigDecimal.ZERO;
            } else {
                saldo = saldo.subtract(amortizacionCapital).setScale(2, RoundingMode.HALF_UP);
            }

            interesesProyectados = interesesProyectados.add(interesMes);
            cronogramaProyectado.add(CuotaSimuladaDTO.builder()
                    .numeroCuota(mes)
                    .montoCuota(pagoTotalMes)
                    .capital(amortizacionCapital)
                    .interes(interesMes)
                    .saldoRestante(saldo)
                    .fechaVencimiento(LocalDate.now().plusMonths(mes))
                    .estado("Proyectada")
                    .build());
        }

        BigDecimal ahorroIntereses = interesesActuales.subtract(interesesProyectados).max(BigDecimal.ZERO);
        int mesesReducidos = Math.max(0, cuotasPendientes - mes);

        return DeudaProyeccionResponseDTO.builder()
                .idDeuda(deuda.getIdDeuda())
                .descripcionDeuda(deuda.getDescripcion())
                .saldoActualBase(saldoActualBase)
                .tasaInteres(tasaAnual)
                .cuotasPendientesActuales(cuotasPendientes)
                .nuevoPlazoMeses(mes)
                .mesesReducidos(mesesReducidos)
                .cuotaBaseMensual(cuotaBase)
                .cuotaConAbonoAdicional(cuotaConAbono)
                .interesesEscenarioActual(interesesActuales)
                .interesesEscenarioProyectado(interesesProyectados)
                .ahorroIntereses(ahorroIntereses)
                .cronogramaProyectado(cronogramaProyectado)
                .build();
    }

    @Override
    @Transactional
    public DeudaConsolidadaResponseDTO consolidarDeudas(ConsolidacionRequestDTO request) {
        Usuario usuario = authenticatedUserProvider.getCurrentUser();
        List<Deuda> deudasOrigen = deudaRepository.findAllById(request.getIdsDeudasAProcesar());

        if (deudasOrigen.size() != request.getIdsDeudasAProcesar().size()) {
            throw new ResourceNotFoundException("Una o más deudas seleccionadas no existen");
        }

        for (Deuda deuda : deudasOrigen) {
            if (!deuda.getUsuario().getIdUsuario().equals(usuario.getIdUsuario())) {
                throw new ForbiddenAccessException("No tiene permisos para consolidar la deuda con id: " + deuda.getIdDeuda());
            }
            if (!"Activo".equalsIgnoreCase(deuda.getEstado()) || deuda.getSaldoPendiente().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessRuleException("La deuda '" + deuda.getDescripcion() + "' no tiene saldo pendiente activo para consolidar");
            }
        }

        BigDecimal montoTotal = deudasOrigen.stream()
                .map(Deuda::getSaldoPendiente)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal sumaPonderada = deudasOrigen.stream()
                .map(d -> d.getSaldoPendiente().multiply(d.getTasaInteres()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal tasaPonderada = montoTotal.compareTo(BigDecimal.ZERO) > 0
                ? sumaPonderada.divide(montoTotal, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        int plazo = request.getNuevoPlazoMeses();
        BigDecimal cuotaMensual = calcularCuotaFrancesa(montoTotal, tasaPonderada, plazo);
        BigDecimal limiteViabilidad = request.getIngresoMensualDeclarado().multiply(BigDecimal.valueOf(0.40));
        if (cuotaMensual.compareTo(limiteViabilidad) > 0) {
            throw new BusinessRuleException("Operación denegada: la cuota proyectada supera el 40% del ingreso mensual declarado");
        }

        DataCatalogo tipoRefinanciacion = dataCatalogoRepository.findById(request.getIdDataCatalogoRefinanciacion())
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de refinanciación no encontrado en data_catalogo"));

        for (Deuda origen : deudasOrigen) {
            origen.setEstado("Consolidada");
            origen.setUsuarioActualizado(usuario.getIdUsuario());
            deudaRepository.save(origen);
        }

        Deuda unificada = new Deuda();
        unificada.setDescripcion("Deuda Unificada por Consolidación");
        unificada.setMonto(montoTotal);
        unificada.setSaldoPendiente(montoTotal);
        unificada.setCuotas(plazo);
        unificada.setTasaInteres(tasaPonderada);
        unificada.setFechaInicio(LocalDate.now());
        unificada.setFechaVencimiento(LocalDate.now().plusMonths(plazo));
        unificada.setEstado("Activo");
        unificada.setUsuario(usuario);
        unificada.setDataCatalogo(tipoRefinanciacion);
        unificada.setUsuarioCreado(usuario.getIdUsuario());

        Deuda guardada = deudaRepository.save(unificada);

        List<CuotaSimuladaDTO> cronograma = generarCronogramaFrances(
                montoTotal, tasaPonderada, plazo, guardada.getFechaInicio(), "Pendiente");

        List<Pago> pagos = cronograma.stream().map(c -> {
            Pago p = new Pago();
            p.setNumeroCuota(c.getNumeroCuota());
            p.setMonto(c.getMontoCuota());
            p.setFechaVencimiento(c.getFechaVencimiento());
            p.setFechaPago(null);
            p.setEstado("Pendiente");
            p.setDeuda(guardada);
            p.setUsuarioCreado(usuario.getIdUsuario());
            return p;
        }).toList();
        pagoRepository.saveAll(pagos);

        return DeudaConsolidadaResponseDTO.builder()
                .idNuevaDeudaUnificada(guardada.getIdDeuda())
                .montoTotalConsolidado(montoTotal)
                .nuevaTasaInteresPonderada(tasaPonderada)
                .cuotaMensualProyectada(cuotaMensual)
                .nuevoPlazoMeses(plazo)
                .mensaje("Consolidación realizada exitosamente con cronograma de pagos generado.")
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PlanPagoResponseDTO generarPlanPago(PlanPagoRequestDTO request) {
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        List<Deuda> activas = deudaRepository.findActivasByUsuario(idUsuario);

        if (activas.isEmpty()) {
            throw new BusinessRuleException("No tiene deudas activas para generar un plan de pago priorizado");
        }

        List<Deuda> ordenadas = new ArrayList<>(activas);
        ordenadas.sort(Comparator.comparingInt(this::obtenerNivelPrioridad)
                .thenComparing(Deuda::getFechaVencimiento)
                .thenComparing(Deuda::getTasaInteres, Comparator.reverseOrder()));

        BigDecimal saldoDisponible = request.getMontoDisponible();
        List<PlanPagoResponseDTO.PlanPagoDetalleDTO> detalle = new ArrayList<>();
        int prioridad = 1;

        for (Deuda deuda : ordenadas) {
            BigDecimal base = deuda.getSaldoPendiente();
            BigDecimal pagoRecomendado = BigDecimal.ZERO;
            String tipoPago = "Sin asignación";

            if (saldoDisponible.compareTo(BigDecimal.ZERO) > 0 && base.compareTo(BigDecimal.ZERO) > 0) {
                pagoRecomendado = saldoDisponible.min(base);
                tipoPago = pagoRecomendado.compareTo(base) == 0 ? "Pago total" : "Pago parcial";
                saldoDisponible = saldoDisponible.subtract(pagoRecomendado);
            }

            int nivel = obtenerNivelPrioridad(deuda);
            detalle.add(PlanPagoResponseDTO.PlanPagoDetalleDTO.builder()
                    .prioridad(prioridad++)
                    .idDeuda(deuda.getIdDeuda())
                    .descripcion(deuda.getDescripcion())
                    .saldoPendiente(base)
                    .tasaInteres(deuda.getTasaInteres())
                    .fechaVencimiento(deuda.getFechaVencimiento())
                    .situacion(nivel == 1 ? "Vencida" : (nivel == 2 ? "Próxima a vencer" : "Vigente"))
                    .pagoRecomendado(pagoRecomendado)
                    .tipoPago(tipoPago)
                    .motivoPrioridad(nivel == 1
                            ? "La deuda se encuentra vencida y requiere atención inmediata."
                            : (nivel == 2 ? "La deuda vence dentro de los próximos 30 días."
                            : "Deuda vigente priorizada por vencimiento y tasa de interés."))
                    .build());
        }

        BigDecimal utilizado = request.getMontoDisponible().subtract(saldoDisponible);

        return PlanPagoResponseDTO.builder()
                .idUsuario(idUsuario)
                .montoDisponible(request.getMontoDisponible())
                .montoUtilizado(utilizado)
                .saldoDisponible(saldoDisponible)
                .totalDeudasEvaluadas(activas.size())
                .detallePlan(detalle)
                .mensaje("Plan de pago priorizado generado correctamente.")
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public DeudaConsultaDniResponseDTO consultarPorDni(String dni, LocalDate fechaInicio, LocalDate fechaFin) {
        if (dni == null || !dni.matches("\\d{8}")) {
            throw new BusinessRuleException("El DNI debe contener exactamente 8 dígitos numéricos");
        }
        if (fechaInicio == null || fechaFin == null || fechaInicio.isAfter(fechaFin)) {
            throw new BusinessRuleException("El rango de fechas es inválido");
        }

        Usuario actual = authenticatedUserProvider.getCurrentUser();
        if (!authenticatedUserProvider.isAdmin() && !actual.getDni().equals(dni)) {
            throw new ForbiddenAccessException("Solo puede consultar deudas correspondientes a su propio DNI");
        }

        List<Deuda> encontradas = deudaRepository.findActivasByDniAndRangoFechas(dni, fechaInicio, fechaFin);
        List<DeudaConsultaDniResponseDTO.DeudaDetalleDTO> detalles = encontradas.stream()
                .map(d -> DeudaConsultaDniResponseDTO.DeudaDetalleDTO.builder()
                        .idDeuda(d.getIdDeuda())
                        .dniCliente(d.getUsuario().getDni())
                        .descripcion(d.getDescripcion())
                        .origenEntidad(d.getDataCatalogo().getDescripcion())
                        .fechaInicio(d.getFechaInicio())
                        .fechaVencimiento(d.getFechaVencimiento())
                        .montoOriginal(d.getMonto())
                        .saldoPendiente(d.getSaldoPendiente())
                        .build())
                .toList();

        return DeudaConsultaDniResponseDTO.builder()
                .mensaje(detalles.isEmpty() ? "No se encontraron deudas para el DNI y periodo ingresado" : "Consulta exitosa.")
                .deudas(detalles)
                .build();
    }

    private Deuda findAndVerifyOwnership(Integer idDeuda) {
        Deuda deuda = deudaRepository.findWithDetailsByIdDeuda(idDeuda)
                .orElseThrow(() -> new ResourceNotFoundException("Deuda no encontrada con id: " + idDeuda));
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        if (!deuda.getUsuario().getIdUsuario().equals(idUsuario) && !authenticatedUserProvider.isAdmin()) {
            throw new ForbiddenAccessException("No tiene permisos para acceder a esta deuda");
        }
        return deuda;
    }

    private DeudaResponseDTO mapearDeudaConConteo(Deuda deuda) {
        long pagadas = pagoRepository.countByDeuda_IdDeudaAndEstadoIgnoreCase(deuda.getIdDeuda(), "Pagado");
        long pendientes = pagoRepository.countByDeuda_IdDeudaAndEstadoIgnoreCase(deuda.getIdDeuda(), "Pendiente");
        return mapper.toDeudaResponseDTO(deuda, pagadas, pendientes);
    }

    private List<CuotaSimuladaDTO> generarCronogramaFrances(
            BigDecimal principal, BigDecimal tasaAnual, int cuotas, LocalDate fechaInicio, String estadoCuota) {
        List<CuotaSimuladaDTO> lista = new ArrayList<>();
        BigDecimal cuotaMensual = calcularCuotaFrancesa(principal, tasaAnual, cuotas);
        BigDecimal tasaMensual = calcularTasaMensual(tasaAnual);
        BigDecimal saldo = principal;

        for (int i = 1; i <= cuotas; i++) {
            BigDecimal interes = saldo.multiply(tasaMensual).setScale(2, RoundingMode.HALF_UP);
            BigDecimal capital;
            BigDecimal cuotaFinal = cuotaMensual;

            if (i == cuotas) {
                capital = saldo;
                cuotaFinal = capital.add(interes).setScale(2, RoundingMode.HALF_UP);
                saldo = BigDecimal.ZERO;
            } else {
                capital = cuotaMensual.subtract(interes);
                if (capital.compareTo(saldo) > 0) {
                    capital = saldo;
                }
                saldo = saldo.subtract(capital).setScale(2, RoundingMode.HALF_UP);
            }

            lista.add(CuotaSimuladaDTO.builder()
                    .numeroCuota(i)
                    .montoCuota(cuotaFinal)
                    .capital(capital)
                    .interes(interes)
                    .saldoRestante(saldo)
                    .fechaVencimiento(fechaInicio.plusMonths(i))
                    .estado(estadoCuota)
                    .build());
        }
        return lista;
    }

    private BigDecimal calcularCuotaFrancesa(BigDecimal monto, BigDecimal tasaAnual, int meses) {
        BigDecimal tasaMensual = calcularTasaMensual(tasaAnual);
        if (tasaMensual.compareTo(BigDecimal.ZERO) == 0) {
            return monto.divide(BigDecimal.valueOf(meses), 2, RoundingMode.HALF_UP);
        }
        double r = tasaMensual.doubleValue();
        double factor = Math.pow(1 + r, meses);
        double cuota = monto.doubleValue() * (r * factor) / (factor - 1);
        return BigDecimal.valueOf(cuota).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calcularTasaMensual(BigDecimal tasaAnual) {
        if (tasaAnual == null || tasaAnual.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return tasaAnual.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);
    }

    private int obtenerNivelPrioridad(Deuda deuda) {
        LocalDate hoy = LocalDate.now();
        if (deuda.getFechaVencimiento().isBefore(hoy)) {
            return 1;
        }
        if (!deuda.getFechaVencimiento().isAfter(hoy.plusDays(30))) {
            return 2;
        }
        return 3;
    }
}
