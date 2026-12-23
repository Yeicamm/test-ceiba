package com.vidacruz.triage.domain.port.in;

import com.vidacruz.triage.domain.model.EstadoPaciente;
import com.vidacruz.triage.domain.model.Paciente;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface CambiarEstadoUseCase {
    Mono<Paciente> cambiar(UUID pacienteId, EstadoPaciente nuevoEstado);
}
