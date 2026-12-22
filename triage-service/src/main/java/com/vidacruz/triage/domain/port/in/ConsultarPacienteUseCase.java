package com.vidacruz.triage.domain.port.in;

import com.vidacruz.triage.domain.model.Paciente;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ConsultarPacienteUseCase {
    Mono<Paciente> consultar(UUID pacienteId);
}
