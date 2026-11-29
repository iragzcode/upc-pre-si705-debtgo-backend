package com.empresa.interfaces.mappers;

import com.empresa.domain.model.CategoriaGasto;
import com.empresa.interfaces.dto.categoria.CategoriaGastoResponseDTO;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class CategoriaGastoMapper {

    public CategoriaGastoResponseDTO toResponseDTO(
            CategoriaGasto categoria,
            BigDecimal gastoAcumulado,
            Integer umbralPorcentaje
    ) {
        BigDecimal acumulado = gastoAcumulado != null ? gastoAcumulado : BigDecimal.ZERO;
        BigDecimal limite = categoria.getLimiteGasto();
        BigDecimal disponible = limite.subtract(acumulado);
        BigDecimal porcentaje = limite.compareTo(BigDecimal.ZERO) > 0
                ? acumulado.multiply(BigDecimal.valueOf(100)).divide(limite, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return CategoriaGastoResponseDTO.builder()
                .idCategoria(categoria.getIdCategoria())
                .idUsuario(categoria.getUsuario().getIdUsuario())
                .nombre(categoria.getNombre())
                .limiteGasto(limite)
                .periodo(categoria.getPeriodo())
                .estado(categoria.getEstado())
                .gastoAcumulado(acumulado)
                .presupuestoDisponible(disponible)
                .porcentajeConsumido(porcentaje)
                .umbralPorcentaje(umbralPorcentaje)
                .build();
    }
}
