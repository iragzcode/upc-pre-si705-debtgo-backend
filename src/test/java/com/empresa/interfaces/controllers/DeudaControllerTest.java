package com.empresa.interfaces.controllers;

import com.empresa.application.services.DeudaService;
import com.empresa.infrastructure.security.JwtProvider;
import com.empresa.infrastructure.security.UsuarioDetailsServiceImpl;
import com.empresa.interfaces.advice.GlobalExceptionHandler;
import com.empresa.interfaces.dto.deuda.CuotaSimuladaDTO;
import com.empresa.interfaces.dto.deuda.DeudaSimulacionRequestDTO;
import com.empresa.interfaces.dto.deuda.DeudaSimulacionResponseDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DeudaController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class DeudaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeudaService deudaService;

    @MockitoBean
    private JwtProvider jwtProvider;

    @MockitoBean
    private UsuarioDetailsServiceImpl usuarioDetailsService;

    @Test
    void simularDeuda_datosValidos_retorna200() throws Exception {
        DeudaSimulacionResponseDTO resp = DeudaSimulacionResponseDTO.builder()
                .monto(new BigDecimal("1200.00"))
                .cuotas(6)
                .tasaInteres(new BigDecimal("18.00"))
                .cuotaMensual(new BigDecimal("210.63"))
                .totalIntereses(new BigDecimal("63.78"))
                .totalAPagar(new BigDecimal("1263.78"))
                .cronograma(List.of(CuotaSimuladaDTO.builder()
                        .numeroCuota(1)
                        .montoCuota(new BigDecimal("210.63"))
                        .fechaVencimiento(LocalDate.of(2026, 12, 1))
                        .estado("Simulación")
                        .build()))
                .build();

        when(deudaService.simularCronograma(any(DeudaSimulacionRequestDTO.class))).thenReturn(resp);

        mockMvc.perform(post("/api/v1/deudas/simular")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\":1200.00,\"cuotas\":6,\"tasaInteres\":18.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cuotaMensual").value(210.63))
                .andExpect(jsonPath("$.cronograma[0].numeroCuota").value(1));

        verify(deudaService, times(1)).simularCronograma(any(DeudaSimulacionRequestDTO.class));
    }

    @Test
    void simularDeuda_cuotasCero_retorna400Validacion() throws Exception {
        mockMvc.perform(post("/api/v1/deudas/simular")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\":1200.00,\"cuotas\":0,\"tasaInteres\":18.00}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details.cuotas").exists());

        verify(deudaService, never()).simularCronograma(any());
    }
}
