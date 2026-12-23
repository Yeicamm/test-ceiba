package com.vidacruz.triage.infrastructure.persistence;

import com.vidacruz.triage.domain.model.EstadoPaciente;
import com.vidacruz.triage.domain.model.NivelTriage;
import com.vidacruz.triage.domain.model.Paciente;
import com.vidacruz.triage.domain.model.SignosVitales;
import com.vidacruz.triage.domain.port.out.PacienteRepositoryPort;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class PacienteRepositoryAdapter implements PacienteRepositoryPort {

    private final PacienteR2dbcRepository repository;

    public PacienteRepositoryAdapter(PacienteR2dbcRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Paciente> guardar(Paciente paciente) {
        return repository.findById(paciente.id())
                .flatMap(existing -> {
                    PacienteEntity entity = toEntity(paciente);
                    entity.marcarExistente();
                    return repository.save(entity);
                })
                .switchIfEmpty(repository.save(toEntity(paciente)))
                .map(this::toDomain);
    }

    @Override
    public Mono<Paciente> buscarPorId(UUID id) {
        return repository.findById(id)
                .doOnNext(PacienteEntity::marcarExistente)
                .map(this::toDomain);
    }

    @Override
    public Flux<Paciente> buscarRegistradosNoEscalados() {
        return repository.findRegistradosNoEscalados().map(this::toDomain);
    }

    @Override
    public Mono<Boolean> marcarEscaladoSiAplica(UUID id) {
        return repository.marcarEscaladoSiAplica(id).map(updated -> updated != null && updated > 0);
    }

    private PacienteEntity toEntity(Paciente paciente) {
        PacienteEntity entity = new PacienteEntity();
        entity.setId(paciente.id());
        entity.setNombreCompleto(paciente.nombreCompleto());
        entity.setEdad(paciente.edad());
        entity.setFrecuenciaCardiaca(paciente.signosVitales().frecuenciaCardiaca());
        entity.setPresionSistolica(paciente.signosVitales().presionSistolica());
        entity.setPresionDiastolica(paciente.signosVitales().presionDiastolica());
        entity.setSpo2(paciente.signosVitales().spo2());
        entity.setTemperatura(paciente.signosVitales().temperatura());
        entity.setDolor(paciente.signosVitales().dolor());
        entity.setGcs(paciente.signosVitales().gcs());
        entity.setQuejaPrincipal(paciente.quejaPrincipal());
        entity.setNivel(paciente.nivel().name());
        entity.setSlaMinutos(paciente.slaMinutos());
        entity.setEstado(paciente.estado().name());
        entity.setEscalado(paciente.escalado());
        entity.setFechaRegistro(paciente.fechaRegistro());
        entity.setFechaEstadoActual(paciente.fechaEstadoActual());
        entity.setFechaEntradaConsulta(paciente.fechaEntradaConsulta());
        return entity;
    }

    private Paciente toDomain(PacienteEntity entity) {
        return new Paciente(
                entity.getId(),
                entity.getNombreCompleto(),
                entity.getEdad(),
                new SignosVitales(
                        entity.getFrecuenciaCardiaca(),
                        entity.getPresionSistolica(),
                        entity.getPresionDiastolica(),
                        entity.getSpo2(),
                        entity.getTemperatura(),
                        entity.getDolor(),
                        entity.getGcs()
                ),
                entity.getQuejaPrincipal(),
                NivelTriage.valueOf(entity.getNivel()),
                entity.getSlaMinutos(),
                EstadoPaciente.valueOf(entity.getEstado()),
                entity.isEscalado(),
                entity.getFechaRegistro(),
                entity.getFechaEstadoActual(),
                entity.getFechaEntradaConsulta()
        );
    }
}
