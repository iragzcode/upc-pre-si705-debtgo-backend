package com.empresa.application.services;

import com.empresa.application.services.impl.AlertaPresupuestoServiceImpl;
import com.empresa.application.services.impl.GastoServiceImpl;
import com.empresa.domain.model.AlertaPresupuesto;
import com.empresa.domain.model.CategoriaGasto;
import com.empresa.domain.model.Gasto;
import com.empresa.domain.model.Usuario;
import com.empresa.infrastructure.repositories.AlertaPresupuestoRepository;
import com.empresa.infrastructure.repositories.CategoriaGastoRepository;
import com.empresa.infrastructure.repositories.GastoRepository;
import com.empresa.infrastructure.security.AuthenticatedUserProvider;
import com.empresa.interfaces.dto.gasto.GastoRequestDTO;
import com.empresa.interfaces.dto.gasto.GastoResponseDTO;
import com.empresa.interfaces.mappers.GastoAlertaMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GastoAlertaChainServiceTest {

    @Mock
    private GastoRepository gastoRepository;
    @Mock
    private CategoriaGastoRepository categoriaRepository;
    @Mock
    private AlertaPresupuestoRepository alertaRepository;
    @Mock
    private AuthenticatedUserProvider authenticatedUserProvider;

    private AlertaPresupuestoServiceImpl alertaService;
    private GastoServiceImpl gastoService;

    private Usuario usuario;
    private CategoriaGasto categoria;

    @BeforeEach
    void setUp() {
        GastoAlertaMapper mapper = new GastoAlertaMapper();
        alertaService = new AlertaPresupuestoServiceImpl(
                alertaRepository, categoriaRepository, gastoRepository, authenticatedUserProvider, mapper);
        gastoService = new GastoServiceImpl(
                gastoRepository, categoriaRepository, alertaRepository, alertaService, authenticatedUserProvider, mapper);

        usuario = new Usuario();
        usuario.setIdUsuario(1);
        usuario.setLogin("cruiz");

        categoria = new CategoriaGasto();
        categoria.setIdCategoria(2);
        categoria.setNombre("Alimentación");
        categoria.setLimiteGasto(new BigDecimal("800.00"));
        categoria.setPeriodo("2026-11");
        categoria.setEstado("Activo");
        categoria.setUsuario(usuario);
    }

    @Test
    void hu12_registrarGastoQueSuperaUmbral_generaAlertaAutomatica() {
        when(authenticatedUserProvider.getCurrentUserId()).thenReturn(1);
        when(categoriaRepository.findById(2)).thenReturn(Optional.of(categoria));
        when(gastoRepository.save(any(Gasto.class))).thenAnswer(inv -> {
            Gasto g = inv.getArgument(0);
            g.setIdGasto(50);
            return g;
        });

        // Acumulado tras registrar el gasto = 700 de 800 -> 87.5% >= umbral 80%
        when(gastoRepository.sumarConsumoPorCategoriaYRango(eq(2), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(new BigDecimal("700.00"));

        AlertaPresupuesto configUmbral = new AlertaPresupuesto();
        configUmbral.setUmbralPorcentaje(80);
        configUmbral.setNivel("Normal");

        AlertaPresupuesto alertaDisparada = new AlertaPresupuesto();
        alertaDisparada.setNivel("Advertencia");
        alertaDisparada.setMensaje("Has alcanzado el 87.5% (S/ 700.00 de S/ 800.00) de tu presupuesto en Alimentación.");

        when(alertaRepository.findTopByCategoria_IdCategoriaAndUsuario_IdUsuarioAndEstadoIgnoreCaseOrderByFechaAlertaDesc(
                2, 1, "Activo"))
                .thenReturn(Optional.of(configUmbral))
                .thenReturn(Optional.of(alertaDisparada));

        GastoRequestDTO req = GastoRequestDTO.builder()
                .descripcion("Supermercado")
                .monto(new BigDecimal("280.00"))
                .fechaGasto(LocalDate.of(2026, 11, 15))
                .idCategoria(2)
                .build();

        GastoResponseDTO response = gastoService.registrar(req);

        assertTrue(response.isAlertaGenerada());
        assertNotNull(response.getMensajeAlerta());
        assertEquals(new BigDecimal("700.00"), response.getTotalAcumuladoCategoria());

        ArgumentCaptor<AlertaPresupuesto> alertaCaptor = ArgumentCaptor.forClass(AlertaPresupuesto.class);
        verify(alertaRepository).save(alertaCaptor.capture());
        assertEquals("Advertencia", alertaCaptor.getValue().getNivel());
        assertFalse(alertaCaptor.getValue().getLeida());
    }
}
