package com.vidacruz.asistente.domain.model;

public record EventoTriage(
        String eventId,
        String tipo,
        String pacienteId,
        String nivel,
        String estado,
        boolean escalado
) {
}
