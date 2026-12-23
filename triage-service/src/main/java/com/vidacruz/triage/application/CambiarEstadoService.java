package com.vidacruz.triage.application;

import com.vidacruz.triage.domain.exception.PacienteNoEncontradoException;
import com.vidacruz.triage.domain.model.AuditoriaClinica;
import com.vidacruz.triage.domain.model.EstadoPaciente;
import com.vidacruz.triage.domain.model.EventoTriage;
import com.vidacruz.triage.domain.model.Paciente;
import com.vidacruz.triage.domain.model.TipoEventoClinico;
import com.vidacruz.triage.domain.port.in.CambiarEstadoUseCase;
import com.vidacruz.triage.domain.port.out.AuditoriaRepositoryPort;
import com.vidacruz.triage.domain.port.out.EventoPublisherPort;
import com.vidacruz.triage.domain.port.out.PacienteRepositoryPort;
import com.vidacruz.triage.domain.service.MaquinaEstados;
import reactor.core.publisher.Mono;

import java.time.Clock;
import java.util.UUID;

public class CambiarEstadoService implements CambiarEstadoUseCase {

    private final PacienteRepositoryPort pacientes;
    private final AuditoriaRepositoryPort auditoria;
    private final EventoPublisherPort eventos;
    private final MaquinaEstados maquinaEstados;
    private final Clock clock;

    public CambiarEstadoService(
            PacienteRepositoryPort pacientes,
            AuditoriaRepositoryPort auditoria,
            EventoPublisherPort eventos,
            MaquinaEstados maquinaEstados,
            Clock clock
    ) {
        this.pacientes = pacientes;
        this.auditoria = auditoria;
        this.eventos = eventos;
        this.maquinaEstados = maquinaEstados;
        this.clock = clock;
    }

    @Override
    public Mono<Paciente> cambiar(UUID pacienteId, EstadoPaciente nuevoEstado) {
        return pacientes.buscarPorId(pacienteId)
                .switchIfEmpty(Mono.error(new PacienteNoEncontradoException(pacienteId)))
                .flatMap(actual -> {
                    maquinaEstados.validar(actual.estado(), nuevoEstado);
                    Paciente actualizado = actual.cambiarEstado(nuevoEstado, clock.instant());
                    TipoEventoClinico tipoAuditoria = nuevoEstado == EstadoPaciente.EN_CONSULTA
                            ? TipoEventoClinico.ENTRADA_CONSULTA
                            : TipoEventoClinico.ALTA;
                    String tipoEvento = nuevoEstado == EstadoPaciente.EN_CONSULTA
                            ? EventoTriage.EN_CONSULTA
                            : EventoTriage.ALTA;
                    return pacientes.guardar(actualizado)
                            .flatMap(guardado -> auditoria.registrar(new AuditoriaClinica(
                                    UUID.randomUUID(),
                                    guardado.fechaEstadoActual(),
                                    guardado.id(),
                                    actual.estado().name(),
                                    guardado.estado().name(),
                                    tipoAuditoria
                            )).thenReturn(guardado))
                            .flatMap(guardado -> eventos.publicar(new EventoTriage(
                                    UUID.randomUUID(),
                                    tipoEvento,
                                    clock.instant(),
                                    guardado.id(),
                                    guardado.nivel(),
                                    guardado.estado(),
                                    guardado.slaMinutos(),
                                    guardado.escalado()
                            )).thenReturn(guardado));
                });
    }
}
