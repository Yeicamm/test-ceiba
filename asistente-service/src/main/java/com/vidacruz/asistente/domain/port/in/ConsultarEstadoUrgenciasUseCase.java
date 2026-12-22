package com.vidacruz.asistente.domain.port.in;

import com.vidacruz.asistente.domain.model.EstadoUrgencias;
import reactor.core.publisher.Mono;

public interface ConsultarEstadoUrgenciasUseCase {
    Mono<EstadoUrgencias> consultar();
}
