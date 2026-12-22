package com.vidacruz.triage.application;

import com.vidacruz.triage.domain.exception.TransicionInvalidaException;
import com.vidacruz.triage.domain.model.EstadoPaciente;
import com.vidacruz.triage.domain.model.NivelTriage;
import com.vidacruz.triage.domain.model.Paciente;
import com.vidacruz.triage.domain.model.SignosVitales;
import com.vidacruz.triage.domain.port.out.PacienteRepositoryPort;
import com.vidacruz.triage.domain.service.MaquinaEstados;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

class CambiarEstadoServiceTest {

    @Test
    void transicionValidaPublicaYActualizaEstado() {
        InMemoryPacientes pacientes = new InMemoryPacientes();
        Paciente paciente = paciente(EstadoPaciente.REGISTRADO);
        pacientes.guardar(paciente).block();
        CambiarEstadoService service = new CambiarEstadoService(
                pacientes,
                auditoria -> Mono.just(auditoria),
                evento -> Mono.empty(),
                new MaquinaEstados(),
                Clock.fixed(Instant.parse("2026-10-29T12:00:00Z"), ZoneOffset.UTC)
        );

        StepVerifier.create(service.cambiar(paciente.id(), EstadoPaciente.EN_CONSULTA))
                .assertNext(actualizado -> {
                    org.junit.jupiter.api.Assertions.assertEquals(EstadoPaciente.EN_CONSULTA, actualizado.estado());
                })
                .verifyComplete();
    }

    @Test
    void transicionInvalidaFalla() {
        InMemoryPacientes pacientes = new InMemoryPacientes();
        Paciente paciente = paciente(EstadoPaciente.ALTA);
        pacientes.guardar(paciente).block();
        CambiarEstadoService service = new CambiarEstadoService(
                pacientes,
                auditoria -> Mono.just(auditoria),
                evento -> Mono.empty(),
                new MaquinaEstados(),
                Clock.systemUTC()
        );

        StepVerifier.create(service.cambiar(paciente.id(), EstadoPaciente.EN_CONSULTA))
                .expectError(TransicionInvalidaException.class)
                .verify();
    }

    private Paciente paciente(EstadoPaciente estado) {
        Instant ahora = Instant.parse("2026-10-29T11:00:00Z");
        return new Paciente(
                UUID.randomUUID(), "Paciente Uno", 40,
                new SignosVitales(80, 120, 80, 98, 36.5, 1, 15),
                "Control", NivelTriage.NO_URGENTE, 60, estado, false, ahora, ahora, null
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
            return Flux.fromIterable(data.values());
        }

        @Override
        public Mono<Boolean> marcarEscaladoSiAplica(UUID id) {
            return Mono.just(false);
        }
    }
}
