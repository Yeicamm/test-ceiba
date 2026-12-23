package com.vidacruz.triage.infrastructure.persistence;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import java.util.UUID;

public interface AuditoriaR2dbcRepository extends ReactiveCrudRepository<AuditoriaEntity, UUID> {
}
