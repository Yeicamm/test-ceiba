package com.vidacruz.triage.application;

import com.vidacruz.triage.domain.exception.PacienteNoEncontradoException;
import com.vidacruz.triage.domain.model.Paciente;
import com.vidacruz.triage.domain.port.in.ConsultarPacienteUseCase;
import com.vidacruz.triage.domain.port.out.PacienteRepositoryPort;
import reactor.core.publisher.Mono;

import java.util.UUID;

public class ConsultarPacienteService implements ConsultarPacienteUseCase {

    private final PacienteRepositoryPort pacientes;

    public ConsultarPacienteService(PacienteRepositoryPort pacientes) {
        this.pacientes = pacientes;
    }

    @Override
    public Mono<Paciente> consultar(UUID pacienteId) {
        return pacientes.buscarPorId(pacienteId)
                .switchIfEmpty(Mono.error(new PacienteNoEncontradoException(pacienteId)));
    }
}
