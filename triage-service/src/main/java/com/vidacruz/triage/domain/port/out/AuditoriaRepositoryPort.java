package com.vidacruz.triage.domain.port.out;

import com.vidacruz.triage.domain.model.AuditoriaClinica;
import reactor.core.publisher.Mono;

public interface AuditoriaRepositoryPort {
    Mono<AuditoriaClinica> registrar(AuditoriaClinica auditoria);
}
