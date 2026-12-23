package com.vidacruz.triage.domain.port.out;

import com.vidacruz.triage.domain.model.EventoTriage;
import reactor.core.publisher.Mono;

public interface EventoPublisherPort {
    Mono<Void> publicar(EventoTriage evento);
}
