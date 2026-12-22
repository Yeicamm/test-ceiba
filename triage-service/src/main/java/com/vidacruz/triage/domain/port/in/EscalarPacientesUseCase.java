package com.vidacruz.triage.domain.port.in;

import reactor.core.publisher.Mono;

public interface EscalarPacientesUseCase {
    Mono<Long> evaluarSla();
}
