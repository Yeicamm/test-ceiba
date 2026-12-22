package com.vidacruz.asistente.application;

import com.vidacruz.asistente.domain.model.EstadoUrgencias;
import com.vidacruz.asistente.domain.port.in.ConsultarEstadoUrgenciasUseCase;
import com.vidacruz.asistente.domain.port.out.EstadoUrgenciasPort;
import reactor.core.publisher.Mono;

public class ConsultarEstadoUrgenciasService implements ConsultarEstadoUrgenciasUseCase {

    private final EstadoUrgenciasPort estadoUrgencias;

    public ConsultarEstadoUrgenciasService(EstadoUrgenciasPort estadoUrgencias) {
        this.estadoUrgencias = estadoUrgencias;
    }

    @Override
    public Mono<EstadoUrgencias> consultar() {
        return estadoUrgencias.consultar();
    }
}
