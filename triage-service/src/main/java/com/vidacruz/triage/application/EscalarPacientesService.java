package com.vidacruz.triage.application;

import com.vidacruz.triage.domain.model.AuditoriaClinica;
import com.vidacruz.triage.domain.model.EstadoPaciente;
import com.vidacruz.triage.domain.model.EventoTriage;
import com.vidacruz.triage.domain.model.Paciente;
import com.vidacruz.triage.domain.model.TipoEventoClinico;
import com.vidacruz.triage.domain.port.in.EscalarPacientesUseCase;
import com.vidacruz.triage.domain.port.out.AlertaEscalamientoPort;
import com.vidacruz.triage.domain.port.out.AuditoriaRepositoryPort;
import com.vidacruz.triage.domain.port.out.EventoPublisherPort;
import com.vidacruz.triage.domain.port.out.PacienteRepositoryPort;
import io.micrometer.core.instrument.MeterRegistry;
import reactor.core.publisher.Mono;

import java.time.Clock;
import java.util.UUID;

public class EscalarPacientesService implements EscalarPacientesUseCase {

    private final PacienteRepositoryPort pacientes;
    private final AuditoriaRepositoryPort auditoria;
    private final EventoPublisherPort eventos;
    private final AlertaEscalamientoPort alertas;
    private final MeterRegistry meterRegistry;
    private final Clock clock;

    public EscalarPacientesService(
            PacienteRepositoryPort pacientes,
            AuditoriaRepositoryPort auditoria,
            EventoPublisherPort eventos,
            AlertaEscalamientoPort alertas,
            MeterRegistry meterRegistry,
            Clock clock
    ) {
        this.pacientes = pacientes;
        this.auditoria = auditoria;
        this.eventos = eventos;
        this.alertas = alertas;
        this.meterRegistry = meterRegistry;
        this.clock = clock;
    }

    @Override
    public Mono<Long> evaluarSla() {
        return pacientes.buscarRegistradosNoEscalados()
                .filter(paciente -> paciente.superoSla(clock.instant()))
                .concatMap(this::escalarSiAplica)
                .filter(Boolean::booleanValue)
                .count();
    }

    private Mono<Boolean> escalarSiAplica(Paciente paciente) {
        if (paciente.estado() != EstadoPaciente.REGISTRADO || paciente.escalado()) {
            return Mono.just(false);
        }
        return pacientes.marcarEscaladoSiAplica(paciente.id())
                .flatMap(marcado -> {
                    if (!marcado) {
                        return Mono.just(false);
                    }
                    Paciente escalado = paciente.marcarEscalado();
                    return auditoria.registrar(new AuditoriaClinica(
                                    UUID.randomUUID(),
                                    clock.instant(),
                                    escalado.id(),
                                    EstadoPaciente.REGISTRADO.name(),
                                    "ESCALADO",
                                    TipoEventoClinico.ESCALAMIENTO
                            ))
                            .then(eventos.publicar(new EventoTriage(
                                    UUID.randomUUID(),
                                    EventoTriage.ESCALADO,
                                    clock.instant(),
                                    escalado.id(),
                                    escalado.nivel(),
                                    escalado.estado(),
                                    escalado.slaMinutos(),
                                    true
                            )))
                            .then(alertas.alertar(escalado))
                            .doOnSuccess(ignored -> meterRegistry.counter("triage.escalamientos").increment())
                            .thenReturn(true);
                });
    }
}
