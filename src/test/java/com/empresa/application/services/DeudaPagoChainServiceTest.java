package com.empresa.application.services;

import com.empresa.application.services.impl.DeudaServiceImpl;
import com.empresa.application.services.impl.PagoServiceImpl;
import com.empresa.domain.exception.BusinessRuleException;
import com.empresa.domain.model.Catalogo;
import com.empresa.domain.model.DataCatalogo;
import com.empresa.domain.model.Deuda;
import com.empresa.domain.model.Pago;
import com.empresa.domain.model.Usuario;
import com.empresa.infrastructure.repositories.DataCatalogoRepository;
import com.empresa.infrastructure.repositories.DeudaRepository;
import com.empresa.infrastructure.repositories.PagoRepository;
import com.empresa.infrastructure.security.AuthenticatedUserProvider;
import com.empresa.interfaces.dto.deuda.*;
import com.empresa.interfaces.dto.pago.PagoEjecucionResponseDTO;
import com.empresa.interfaces.mappers.DeudaPagoMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeudaPagoChainServiceTest {

    @Mock
    private DeudaRepository deudaRepository;
    @Mock
    private PagoRepository pagoRepository;
    @Mock
    private DataCatalogoRepository dataCatalogoRepository;
    @Mock
    private AuthenticatedUserProvider authenticatedUserProvider;

    private DeudaServiceImpl deudaService;
    private PagoServiceImpl pagoService;

    private Usuario usuario;
    private DataCatalogo tipoDeuda;

    @BeforeEach
    void setUp() {
        DeudaPagoMapper mapper = new DeudaPagoMapper();
        deudaService = new DeudaServiceImpl(
                deudaRepository, pagoRepository, dataCatalogoRepository, authenticatedUserProvider, mapper);
        pagoService = new PagoServiceImpl(
                pagoRepository, deudaRepository, authenticatedUserProvider, mapper);

        usuario = new Usuario();
        usuario.setIdUsuario(1);
        usuario.setLogin("cruiz");
        usuario.setEstado("Activo");

        Catalogo cat = new Catalogo(1, "Tipo de Deuda", "Activo");
        tipoDeuda = new DataCatalogo(1, "Préstamo Bancario", "Activo", cat);
    }

    @Test
    void hu05_simularCronograma_calculaSinPersistir() {
        DeudaSimulacionRequestDTO req = DeudaSimulacionRequestDTO.builder()
                .monto(new BigDecimal("1200.00"))
                .cuotas(6)
                .tasaInteres(new BigDecimal("18.00"))
                .fechaInicio(LocalDate.of(2026, 11, 1))
                .build();

        DeudaSimulacionResponseDTO res = deudaService.simularCronograma(req);

        assertEquals(6, res.getCronograma().size());
        assertTrue(res.getCuotaMensual().compareTo(new BigDecimal("200.00")) > 0);
        assertEquals(BigDecimal.ZERO, res.getCronograma().get(5).getSaldoRestante());
        verifyNoInteractions(deudaRepository, pagoRepository);
    }

    @Test
    void hu05_registrarConCuotas_guardaDeudaConSaldoPendienteYGeneraNCuotas() {
        when(authenticatedUserProvider.getCurrentUser()).thenReturn(usuario);
        when(dataCatalogoRepository.findById(1)).thenReturn(Optional.of(tipoDeuda));
        when(deudaRepository.save(any(Deuda.class))).thenAnswer(inv -> {
            Deuda d = inv.getArgument(0);
            d.setIdDeuda(10);
            return d;
        });
        when(pagoRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        DeudaRequestDTO req = DeudaRequestDTO.builder()
                .descripcion("Préstamo BBVA")
                .monto(new BigDecimal("1200.00"))
                .cuotas(6)
                .tasaInteres(BigDecimal.ZERO)
                .fechaInicio(LocalDate.of(2026, 11, 1))
                .idDataCatalogo(1)
                .build();

        DeudaResponseDTO res = deudaService.registrarConCuotas(req);

        assertEquals(10, res.getIdDeuda());
        assertEquals(new BigDecimal("1200.00"), res.getSaldoPendiente());
        assertEquals(6L, res.getCuotasPendientes());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Pago>> pagosCaptor = ArgumentCaptor.forClass(List.class);
        verify(pagoRepository).saveAll(pagosCaptor.capture());
        List<Pago> cuotasGeneradas = pagosCaptor.getValue();
        assertEquals(6, cuotasGeneradas.size());
        assertEquals(1, cuotasGeneradas.get(0).getNumeroCuota());
        assertEquals("Pendiente", cuotasGeneradas.get(0).getEstado());
        assertNull(cuotasGeneradas.get(0).getFechaPago());
        assertEquals(LocalDate.of(2026, 12, 1), cuotasGeneradas.get(0).getFechaVencimiento());
    }

    @Test
    void hu18_pagarCuota_descuentaSaldoPendienteYMarcaDeudaPagadaAlCompletar() {
        Deuda deuda = new Deuda();
        deuda.setIdDeuda(1);
        deuda.setDescripcion("Préstamo personal");
        deuda.setMonto(new BigDecimal("400.00"));
        deuda.setSaldoPendiente(new BigDecimal("200.00"));
        deuda.setCuotas(2);
        deuda.setTasaInteres(BigDecimal.ZERO);
        deuda.setEstado("Activo");
        deuda.setUsuario(usuario);

        Pago pago = new Pago();
        pago.setIdPago(2);
        pago.setNumeroCuota(2);
        pago.setMonto(new BigDecimal("200.00"));
        pago.setFechaVencimiento(LocalDate.of(2026, 12, 1));
        pago.setEstado("Pendiente");
        pago.setDeuda(deuda);

        when(pagoRepository.findWithDeudaByIdPago(2)).thenReturn(Optional.of(pago));
        when(authenticatedUserProvider.getCurrentUserId()).thenReturn(1);
        when(pagoRepository.countByDeuda_IdDeudaAndEstadoIgnoreCase(1, "Pendiente")).thenReturn(0L);

        PagoEjecucionResponseDTO res = pagoService.pagarCuota(2);

        assertEquals("Pagado", res.getEstadoPago());
        assertEquals(BigDecimal.ZERO, res.getNuevoSaldoPendienteDeuda());
        assertEquals("Pagado", res.getEstadoDeuda());
        assertNotNull(res.getFechaPago());
        verify(pagoRepository).save(pago);
        verify(deudaRepository).save(deuda);
    }

    @Test
    void hu18_pagarCuotaYaPagada_lanzaExcepcionDeNegocio() {
        Deuda deuda = new Deuda();
        deuda.setIdDeuda(1);
        deuda.setUsuario(usuario);

        Pago pago = new Pago();
        pago.setIdPago(1);
        pago.setNumeroCuota(1);
        pago.setEstado("Pagado");
        pago.setDeuda(deuda);

        when(pagoRepository.findWithDeudaByIdPago(1)).thenReturn(Optional.of(pago));
        when(authenticatedUserProvider.getCurrentUserId()).thenReturn(1);

        assertThrows(BusinessRuleException.class, () -> pagoService.pagarCuota(1));
    }

    @Test
    void hu25_proyectarPagoAnticipado_usaSaldoPendienteRealYCalculaAhorro() {
        Deuda deuda = new Deuda();
        deuda.setIdDeuda(1);
        deuda.setDescripcion("Tarjeta BCP");
        deuda.setMonto(new BigDecimal("2400.00"));
        deuda.setSaldoPendiente(new BigDecimal("1800.00"));
        deuda.setCuotas(12);
        deuda.setTasaInteres(new BigDecimal("24.00"));
        deuda.setEstado("Activo");
        deuda.setUsuario(usuario);
        deuda.setDataCatalogo(tipoDeuda);

        when(deudaRepository.findWithDetailsByIdDeuda(1)).thenReturn(Optional.of(deuda));
        when(authenticatedUserProvider.getCurrentUserId()).thenReturn(1);
        when(pagoRepository.countByDeuda_IdDeudaAndEstadoIgnoreCase(1, "Pendiente")).thenReturn(9L);

        DeudaProyeccionRequestDTO req = DeudaProyeccionRequestDTO.builder()
                .abonoAdicionalMensual(new BigDecimal("150.00"))
                .abonoExtraordinarioInicial(new BigDecimal("200.00"))
                .build();

        DeudaProyeccionResponseDTO res = deudaService.proyectarPagoAnticipado(1, req);

        assertEquals(new BigDecimal("1800.00"), res.getSaldoActualBase());
        assertEquals(9, res.getCuotasPendientesActuales());
        assertTrue(res.getNuevoPlazoMeses() < 9);
        assertTrue(res.getMesesReducidos() > 0);
        assertTrue(res.getAhorroIntereses().compareTo(BigDecimal.ZERO) > 0);
    }
}
