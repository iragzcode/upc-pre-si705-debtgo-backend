package com.empresa.interfaces.mappers;

import com.empresa.domain.model.AlertaPresupuesto;
import com.empresa.domain.model.Gasto;
import com.empresa.interfaces.dto.alerta.AlertaPresupuestoResponseDTO;
import com.empresa.interfaces.dto.gasto.GastoResponseDTO;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class GastoAlertaMapper {

    public GastoResponseDTO toGastoResponseDTO(
            Gasto gasto,
            BigDecimal totalAcumulado,
            boolean alertaGenerada,
            String mensajeAlerta
    ) {
        return GastoResponseDTO.builder()
                .idGasto(gasto.getIdGasto())
                .descripcion(gasto.getDescripcion())
                .monto(gasto.getMonto())
                .fechaGasto(gasto.getFechaGasto())
                .idCategoria(gasto.getCategoria().getIdCategoria())
                .categoriaNombre(gasto.getCategoria().getNombre())
                .periodo(gasto.getCategoria().getPeriodo())
                .estado(gasto.getEstado())
                .totalAcumuladoCategoria(totalAcumulado)
                .limiteCategoria(gasto.getCategoria().getLimiteGasto())
                .alertaGenerada(alertaGenerada)
                .mensajeAlerta(mensajeAlerta)
                .build();
    }

    public AlertaPresupuestoResponseDTO toAlertaResponseDTO(AlertaPresupuesto alerta) {
        return AlertaPresupuestoResponseDTO.builder()
                .idAlerta(alerta.getIdAlerta())
                .umbralPorcentaje(alerta.getUmbralPorcentaje())
                .mensaje(alerta.getMensaje())
                .nivel(alerta.getNivel())
                .leida(alerta.getLeida())
                .fechaAlerta(alerta.getFechaAlerta())
                .idCategoria(alerta.getCategoria() != null ? alerta.getCategoria().getIdCategoria() : null)
                .categoriaNombre(alerta.getCategoria() != null ? alerta.getCategoria().getNombre() : null)
                .periodo(alerta.getCategoria() != null ? alerta.getCategoria().getPeriodo() : null)
                .estado(alerta.getEstado())
                .build();
    }
}
