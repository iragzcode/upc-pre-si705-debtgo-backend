package com.empresa.interfaces.dto.alerta;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertaPresupuestoResponseDTO {
    private Integer idAlerta;
    private Integer umbralPorcentaje;
    private String mensaje;
    private String nivel;
    private Boolean leida;
    private LocalDateTime fechaAlerta;
    private Integer idCategoria;
    private String categoriaNombre;
    private String periodo;
    private String estado;
}
