package com.vidacruz.triage.application;

import com.vidacruz.triage.domain.model.AuditoriaClinica;
import com.vidacruz.triage.domain.model.EstadoPaciente;
import com.vidacruz.triage.domain.model.EventoTriage;
import com.vidacruz.triage.domain.model.NivelTriage;
import com.vidacruz.triage.domain.model.Paciente;
import com.vidacruz.triage.domain.model.SignosVitales;
import com.vidacruz.triage.domain.model.TipoEventoClinico;
import com.vidacruz.triage.domain.port.in.RegistrarPacienteUseCase;
import com.vidacruz.triage.domain.port.out.AuditoriaRepositoryPort;
import com.vidacruz.triage.domain.port.out.EventoPublisherPort;
import com.vidacruz.triage.domain.port.out.PacienteRepositoryPort;
import com.vidacruz.triage.domain.service.ClasificadorTriage;
import com.vidacruz.triage.domain.service.ValidadorPaciente;
import io.micrometer.core.instrument.MeterRegistry;
import reactor.core.publisher.Mono;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public class RegistrarPacienteService implements RegistrarPacienteUseCase {

    private final ValidadorPaciente validador;
    private final ClasificadorTriage clasificador;
    private final PacienteRepositoryPort pacientes;
    private final AuditoriaRepositoryPort auditoria;
    private final EventoPublisherPort eventos;
    private final Map<NivelTriage, Integer> slaPorNivel;
    private final MeterRegistry meterRegistry;
    private final Clock clock;

    public RegistrarPacienteService(
            ValidadorPaciente validador,
            ClasificadorTriage clasificador,
            PacienteRepositoryPort pacientes,
            AuditoriaRepositoryPort auditoria,
            EventoPublisherPort eventos,
            Map<NivelTriage, Integer> slaPorNivel,
            MeterRegistry meterRegistry,
            Clock clock
    ) {
        this.validador = validador;
        this.clasificador = clasificador;
        this.pacientes = pacientes;
        this.auditoria = auditoria;
        this.eventos = eventos;
        this.slaPorNivel = slaPorNivel;
        this.meterRegistry = meterRegistry;
        this.clock = clock;
    }

    @Override
    public Mono<Paciente> registrar(String nombreCompleto, int edad, SignosVitales signos, String quejaPrincipal) {
        return Mono.fromCallable(() -> {
                    validador.validar(nombreCompleto, edad, signos, quejaPrincipal);
                    NivelTriage nivel = clasificador.clasificar(signos, quejaPrincipal);
                    Instant ahora = clock.instant();
                    return new Paciente(
                            UUID.randomUUID(),
                            nombreCompleto.trim(),
                            edad,
                            signos,
                            quejaPrincipal.trim(),
                            nivel,
                            slaPorNivel.get(nivel),
                            EstadoPaciente.REGISTRADO,
                            false,
                            ahora,
                            ahora,
                            null
                    );
                })
                .flatMap(pacientes::guardar)
                .flatMap(paciente -> auditoria.registrar(new AuditoriaClinica(
                                UUID.randomUUID(),
                                paciente.fechaRegistro(),
                                paciente.id(),
                                null,
                                EstadoPaciente.REGISTRADO.name(),
                                TipoEventoClinico.REGISTRO
                        )).thenReturn(paciente)
                )
                .flatMap(paciente -> eventos.publicar(evento(paciente, EventoTriage.REGISTRADO)).thenReturn(paciente))
                .doOnNext(paciente -> meterRegistry.counter("triage.clasificaciones", "nivel", paciente.nivel().name()).increment());
    }

    private EventoTriage evento(Paciente paciente, String tipo) {
        return new EventoTriage(
                UUID.randomUUID(),
                tipo,
                clock.instant(),
                paciente.id(),
                paciente.nivel(),
                paciente.estado(),
                paciente.slaMinutos(),
                paciente.escalado()
        );
    }
}
