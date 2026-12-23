package com.vidacruz.triage.domain.port.out;

import com.vidacruz.triage.domain.model.Paciente;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface PacienteRepositoryPort {
    Mono<Paciente> guardar(Paciente paciente);

    Mono<Paciente> buscarPorId(UUID id);

    Flux<Paciente> buscarRegistradosNoEscalados();

    Mono<Boolean> marcarEscaladoSiAplica(UUID id);
}
