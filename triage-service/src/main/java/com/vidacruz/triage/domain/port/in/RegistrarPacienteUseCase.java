package com.vidacruz.triage.domain.port.in;

import com.vidacruz.triage.domain.model.Paciente;
import com.vidacruz.triage.domain.model.SignosVitales;
import reactor.core.publisher.Mono;

public interface RegistrarPacienteUseCase {
    Mono<Paciente> registrar(String nombreCompleto, int edad, SignosVitales signos, String quejaPrincipal);
}
