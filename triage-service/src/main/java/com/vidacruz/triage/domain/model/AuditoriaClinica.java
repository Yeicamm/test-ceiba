package com.vidacruz.triage.domain.model;

import java.time.Instant;
import java.util.UUID;

public record AuditoriaClinica(
        UUID id,
        Instant timestamp,
        UUID pacienteId,
        String estadoAnterior,
        String estadoNuevo,
        TipoEventoClinico tipoEvento
) {
}
