package com.vidacruz.triage.infrastructure.persistence;

import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface PacienteR2dbcRepository extends ReactiveCrudRepository<PacienteEntity, UUID> {

    @Query("SELECT * FROM pacientes WHERE estado = 'REGISTRADO' AND escalado = FALSE")
    Flux<PacienteEntity> findRegistradosNoEscalados();

    @Modifying
    @Query("UPDATE pacientes SET escalado = TRUE WHERE id = :id AND estado = 'REGISTRADO' AND escalado = FALSE")
    Mono<Integer> marcarEscaladoSiAplica(UUID id);
}
