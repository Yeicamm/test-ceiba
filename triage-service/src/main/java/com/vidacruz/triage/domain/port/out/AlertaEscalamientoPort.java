package com.vidacruz.triage.domain.port.out;

import com.vidacruz.triage.domain.model.Paciente;
import reactor.core.publisher.Mono;

public interface AlertaEscalamientoPort {
    Mono<Void> alertar(Paciente paciente);
}
