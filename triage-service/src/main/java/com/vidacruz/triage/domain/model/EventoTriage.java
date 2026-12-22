package com.vidacruz.triage.domain.model;

import java.time.Instant;
import java.util.UUID;

public record EventoTriage(
        UUID eventId,
        String tipo,
        Instant ocurridoEn,
        UUID pacienteId,
        NivelTriage nivel,
        EstadoPaciente estado,
        int slaMinutos,
        boolean escalado
) {
    public static final String REGISTRADO = "paciente_registrado";
    public static final String EN_CONSULTA = "paciente_en_consulta";
    public static final String ALTA = "paciente_alta";
    public static final String ESCALADO = "paciente_escalado";
}
