package com.empresa.application.services.impl;

import com.empresa.application.services.PagoService;
import com.empresa.domain.exception.BusinessRuleException;
import com.empresa.domain.exception.ForbiddenAccessException;
import com.empresa.domain.exception.ResourceNotFoundException;
import com.empresa.domain.model.Deuda;
import com.empresa.domain.model.Pago;
import com.empresa.infrastructure.repositories.DeudaRepository;
import com.empresa.infrastructure.repositories.PagoRepository;
import com.empresa.infrastructure.security.AuthenticatedUserProvider;
import com.empresa.interfaces.dto.pago.PagoEjecucionResponseDTO;
import com.empresa.interfaces.dto.pago.PagoResponseDTO;
import com.empresa.interfaces.mappers.DeudaPagoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PagoServiceImpl implements PagoService {

    private final PagoRepository pagoRepository;
    private final DeudaRepository deudaRepository;
    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final DeudaPagoMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<PagoResponseDTO> listarPorDeuda(Integer idDeuda, String estado) {
        Deuda deuda = deudaRepository.findWithDetailsByIdDeuda(idDeuda)
                .orElseThrow(() -> new ResourceNotFoundException("Deuda no encontrada con id: " + idDeuda));

        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        if (!deuda.getUsuario().getIdUsuario().equals(idUsuario) && !authenticatedUserProvider.isAdmin()) {
            throw new ForbiddenAccessException("No tiene permisos para consultar las cuotas de esta deuda");
        }

        List<Pago> pagos = (estado != null && !estado.isBlank())
                ? pagoRepository.findByDeuda_IdDeudaAndEstadoIgnoreCaseOrderByNumeroCuotaAsc(idDeuda, estado.trim())
                : pagoRepository.findByDeuda_IdDeudaOrderByNumeroCuotaAsc(idDeuda);

        return pagos.stream().map(mapper::toPagoResponseDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoResponseDTO> listarConFiltros(String estado, LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio != null && fechaFin != null && fechaInicio.isAfter(fechaFin)) {
            throw new BusinessRuleException("La fecha de inicio no puede ser posterior a la fecha fin");
        }
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();
        String estadoFiltro = (estado != null && !estado.isBlank()) ? estado.trim() : null;

        return pagoRepository.findByUsuarioWithFilters(idUsuario, estadoFiltro, fechaInicio, fechaFin)
                .stream()
                .map(mapper::toPagoResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public PagoEjecucionResponseDTO pagarCuota(Integer idPago) {
        Pago pago = pagoRepository.findWithDeudaByIdPago(idPago)
                .orElseThrow(() -> new ResourceNotFoundException("Cuota de pago no encontrada con id: " + idPago));

        Deuda deuda = pago.getDeuda();
        Integer idUsuario = authenticatedUserProvider.getCurrentUserId();

        if (!deuda.getUsuario().getIdUsuario().equals(idUsuario) && !authenticatedUserProvider.isAdmin()) {
            throw new ForbiddenAccessException("No tiene permisos para pagar esta cuota");
        }
        if ("Pagado".equalsIgnoreCase(pago.getEstado())) {
            throw new BusinessRuleException("La cuota N° " + pago.getNumeroCuota() + " ya se encuentra pagada");
        }

        LocalDate fechaPagoHoy = LocalDate.now();
        pago.setEstado("Pagado");
        pago.setFechaPago(fechaPagoHoy);
        pago.setUsuarioActualizado(idUsuario);
        pagoRepository.save(pago);

        BigDecimal nuevoSaldo = deuda.getSaldoPendiente().subtract(pago.getMonto()).max(BigDecimal.ZERO);
        long cuotasPendientesRestantes = pagoRepository.countByDeuda_IdDeudaAndEstadoIgnoreCase(deuda.getIdDeuda(), "Pendiente");

        if (nuevoSaldo.compareTo(BigDecimal.ZERO) <= 0 || cuotasPendientesRestantes == 0) {
            nuevoSaldo = BigDecimal.ZERO;
            deuda.setEstado("Pagado");
        }
        deuda.setSaldoPendiente(nuevoSaldo);
        deuda.setUsuarioActualizado(idUsuario);
        deudaRepository.save(deuda);

        return PagoEjecucionResponseDTO.builder()
                .idPago(pago.getIdPago())
                .numeroCuota(pago.getNumeroCuota())
                .montoPagado(pago.getMonto())
                .fechaPago(fechaPagoHoy)
                .estadoPago(pago.getEstado())
                .idDeuda(deuda.getIdDeuda())
                .nuevoSaldoPendienteDeuda(deuda.getSaldoPendiente())
                .estadoDeuda(deuda.getEstado())
                .mensaje("Cuota pagada correctamente y saldo pendiente actualizado.")
                .build();
    }
}
