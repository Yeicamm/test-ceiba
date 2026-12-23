package com.vidacruz.asistente.domain.port.out;

import com.vidacruz.asistente.domain.model.EstadoUrgencias;
import com.vidacruz.asistente.domain.model.EventoTriage;
import reactor.core.publisher.Mono;

public interface EstadoUrgenciasPort {
    Mono<Void> aplicar(EventoTriage evento);

    Mono<EstadoUrgencias> consultar();
}
