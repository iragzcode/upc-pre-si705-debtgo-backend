package com.empresa.interfaces.dto.pago;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagoEjecucionResponseDTO {
    private Integer idPago;
    private Integer numeroCuota;
    private BigDecimal montoPagado;
    private LocalDate fechaPago;
    private String estadoPago;
    private Integer idDeuda;
    private BigDecimal nuevoSaldoPendienteDeuda;
    private String estadoDeuda;
    private String mensaje;
}
