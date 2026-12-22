package com.vidacruz.triage.infrastructure.persistence;

import com.vidacruz.triage.domain.model.AuditoriaClinica;
import com.vidacruz.triage.domain.model.TipoEventoClinico;
import com.vidacruz.triage.domain.port.out.AuditoriaRepositoryPort;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class AuditoriaRepositoryAdapter implements AuditoriaRepositoryPort {

    private final AuditoriaR2dbcRepository repository;

    public AuditoriaRepositoryAdapter(AuditoriaR2dbcRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<AuditoriaClinica> registrar(AuditoriaClinica auditoria) {
        AuditoriaEntity entity = new AuditoriaEntity();
        entity.setId(auditoria.id());
        entity.setTimestamp(auditoria.timestamp());
        entity.setPacienteId(auditoria.pacienteId());
        entity.setEstadoAnterior(auditoria.estadoAnterior());
        entity.setEstadoNuevo(auditoria.estadoNuevo());
        entity.setTipoEvento(auditoria.tipoEvento().name());
        return repository.save(entity).map(saved -> new AuditoriaClinica(
                saved.getId(),
                saved.getTimestamp(),
                saved.getPacienteId(),
                saved.getEstadoAnterior(),
                saved.getEstadoNuevo(),
                TipoEventoClinico.valueOf(saved.getTipoEvento())
        ));
    }
}
