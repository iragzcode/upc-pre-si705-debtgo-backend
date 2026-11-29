package com.empresa.interfaces.mappers;

import com.empresa.domain.model.Deuda;
import com.empresa.domain.model.Pago;
import com.empresa.interfaces.dto.deuda.DeudaResponseDTO;
import com.empresa.interfaces.dto.pago.PagoResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class DeudaPagoMapper {

    public DeudaResponseDTO toDeudaResponseDTO(Deuda deuda, long cuotasPagadas, long cuotasPendientes) {
        return DeudaResponseDTO.builder()
                .idDeuda(deuda.getIdDeuda())
                .descripcion(deuda.getDescripcion())
                .monto(deuda.getMonto())
                .saldoPendiente(deuda.getSaldoPendiente())
                .cuotas(deuda.getCuotas())
                .tasaInteres(deuda.getTasaInteres())
                .fechaInicio(deuda.getFechaInicio())
                .fechaVencimiento(deuda.getFechaVencimiento())
                .estado(deuda.getEstado())
                .idDataCatalogo(deuda.getDataCatalogo().getIdDataCatalogo())
                .tipoDeuda(deuda.getDataCatalogo().getDescripcion())
                .idUsuario(deuda.getUsuario().getIdUsuario())
                .cuotasPagadas(cuotasPagadas)
                .cuotasPendientes(cuotasPendientes)
                .build();
    }

    public PagoResponseDTO toPagoResponseDTO(Pago pago) {
        return PagoResponseDTO.builder()
                .idPago(pago.getIdPago())
                .numeroCuota(pago.getNumeroCuota())
                .monto(pago.getMonto())
                .fechaVencimiento(pago.getFechaVencimiento())
                .fechaPago(pago.getFechaPago())
                .estado(pago.getEstado())
                .idDeuda(pago.getDeuda().getIdDeuda())
                .descripcionDeuda(pago.getDeuda().getDescripcion())
                .build();
    }
}
