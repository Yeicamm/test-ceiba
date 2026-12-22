package com.vidacruz.triage.application;

import com.vidacruz.triage.domain.model.EstadoPaciente;
import com.vidacruz.triage.domain.model.EventoTriage;
import com.vidacruz.triage.domain.model.NivelTriage;
import com.vidacruz.triage.domain.model.Paciente;
import com.vidacruz.triage.domain.model.SignosVitales;
import com.vidacruz.triage.domain.port.out.PacienteRepositoryPort;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EscalarPacientesServiceTest {

    @Test
    void escalaUnaSolaVezYNoEscalaSiYaEstaEnConsulta() {
        Instant ahora = Instant.parse("2026-10-29T12:10:00Z");
        InMemoryPacientes pacientes = new InMemoryPacientes();
        Paciente vencido = paciente(EstadoPaciente.REGISTRADO, false, ahora.minusSeconds(6 * 60));
        Paciente enConsulta = paciente(EstadoPaciente.EN_CONSULTA, false, ahora.minusSeconds(20 * 60));
        pacientes.guardar(vencido).block();
        pacientes.guardar(enConsulta).block();

        List<EventoTriage> eventos = new ArrayList<>();
        EscalarPacientesService service = new EscalarPacientesService(
                pacientes,
                auditoria -> Mono.just(auditoria),
                evento -> {
                    eventos.add(evento);
                    return Mono.empty();
                },
                paciente -> Mono.empty(),
                new SimpleMeterRegistry(),
                Clock.fixed(ahora, ZoneOffset.UTC)
        );

        StepVerifier.create(service.evaluarSla()).expectNext(1L).verifyComplete();
        StepVerifier.create(service.evaluarSla()).expectNext(0L).verifyComplete();
        assertEquals(1, eventos.size());
        assertEquals(EventoTriage.ESCALADO, eventos.getFirst().tipo());
    }

    private Paciente paciente(EstadoPaciente estado, boolean escalado, Instant registro) {
        return new Paciente(
                UUID.randomUUID(),
                "Paciente Uno",
                40,
                new SignosVitales(130, 180, 110, 97, 36.8, 8, 15),
                "Dolor toracico",
                NivelTriage.CRITICO,
                5,
                estado,
                escalado,
                registro,
                registro,
                estado == EstadoPaciente.EN_CONSULTA ? registro.plusSeconds(60) : null
        );
    }

    private static class InMemoryPacientes implements PacienteRepositoryPort {
        private final Map<UUID, Paciente> data = new ConcurrentHashMap<>();

        @Override
        public Mono<Paciente> guardar(Paciente paciente) {
            data.put(paciente.id(), paciente);
            return Mono.just(paciente);
        }

        @Override
        public Mono<Paciente> buscarPorId(UUID id) {
            return Mono.justOrEmpty(data.get(id));
        }

        @Override
        public Flux<Paciente> buscarRegistradosNoEscalados() {
            return Flux.fromIterable(data.values())
                    .filter(p -> p.estado() == EstadoPaciente.REGISTRADO && !p.escalado());
        }

        @Override
        public Mono<Boolean> marcarEscaladoSiAplica(UUID id) {
            Paciente actual = data.get(id);
            if (actual == null || actual.estado() != EstadoPaciente.REGISTRADO || actual.escalado()) {
                return Mono.just(false);
            }
            data.put(id, actual.marcarEscalado());
            return Mono.just(true);
        }
    }
}
