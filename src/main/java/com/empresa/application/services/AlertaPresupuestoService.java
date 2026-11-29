package com.empresa.application.services;

import com.empresa.interfaces.dto.alerta.AlertaPresupuestoResponseDTO;
import com.empresa.interfaces.dto.alerta.AlertaUmbralRequestDTO;

import java.util.List;

public interface AlertaPresupuestoService {
    List<AlertaPresupuestoResponseDTO> listarPorUsuarioAutenticado(boolean soloNoLeidas, String nivel);
    AlertaPresupuestoResponseDTO configurarUmbral(Integer idCategoria, AlertaUmbralRequestDTO request);
    void marcarComoLeida(Integer idAlerta);
    void evaluarYGenerarAlertaSiAplica(Integer idCategoria);
    Integer obtenerUmbralConfigurado(Integer idCategoria, Integer idUsuario);
}
