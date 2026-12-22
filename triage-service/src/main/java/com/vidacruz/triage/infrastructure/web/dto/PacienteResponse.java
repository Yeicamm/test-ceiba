package com.vidacruz.triage.infrastructure.web.dto;

import com.vidacruz.triage.domain.model.Paciente;

import java.time.Instant;
import java.util.UUID;

public record PacienteResponse(
        UUID id,
        String nombreCompleto,
        int edad,
        int frecuenciaCardiaca,
        int presionSistolica,
        int presionDiastolica,
        int spo2,
        double temperatura,
        int dolor,
        int gcs,
        String quejaPrincipal,
        String nivel,
        int slaMinutos,
        String estado,
        boolean escalado,
        Instant fechaRegistro,
        Instant fechaEstadoActual,
        long minutosEnEstadoActual
) {
    public static PacienteResponse from(Paciente paciente, Instant ahora) {
        return new PacienteResponse(
                paciente.id(),
                paciente.nombreCompleto(),
                paciente.edad(),
                paciente.signosVitales().frecuenciaCardiaca(),
                paciente.signosVitales().presionSistolica(),
                paciente.signosVitales().presionDiastolica(),
                paciente.signosVitales().spo2(),
                paciente.signosVitales().temperatura(),
                paciente.signosVitales().dolor(),
                paciente.signosVitales().gcs(),
                paciente.quejaPrincipal(),
                paciente.nivel().name(),
                paciente.slaMinutos(),
                paciente.estado().name(),
                paciente.escalado(),
                paciente.fechaRegistro(),
                paciente.fechaEstadoActual(),
                paciente.minutosEnEstadoActual(ahora)
        );
    }

    public static PacienteResponse registro(Paciente paciente) {
        return from(paciente, paciente.fechaRegistro());
    }
}
