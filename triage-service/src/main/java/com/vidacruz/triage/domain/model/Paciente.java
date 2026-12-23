package com.vidacruz.triage.domain.model;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public record Paciente(
        UUID id,
        String nombreCompleto,
        int edad,
        SignosVitales signosVitales,
        String quejaPrincipal,
        NivelTriage nivel,
        int slaMinutos,
        EstadoPaciente estado,
        boolean escalado,
        Instant fechaRegistro,
        Instant fechaEstadoActual,
        Instant fechaEntradaConsulta
) {

    public Paciente cambiarEstado(EstadoPaciente nuevoEstado, Instant ahora) {
        Instant entradaConsulta = fechaEntradaConsulta;
        if (nuevoEstado == EstadoPaciente.EN_CONSULTA && entradaConsulta == null) {
            entradaConsulta = ahora;
        }
        return new Paciente(
                id, nombreCompleto, edad, signosVitales, quejaPrincipal, nivel, slaMinutos,
                nuevoEstado, escalado, fechaRegistro, ahora, entradaConsulta
        );
    }

    public Paciente marcarEscalado() {
        return new Paciente(
                id, nombreCompleto, edad, signosVitales, quejaPrincipal, nivel, slaMinutos,
                estado, true, fechaRegistro, fechaEstadoActual, fechaEntradaConsulta
        );
    }

    public long minutosEnEstadoActual(Instant ahora) {
        return Duration.between(fechaEstadoActual, ahora).toMinutes();
    }

    public boolean superoSla(Instant ahora) {
        return estado == EstadoPaciente.REGISTRADO
                && Duration.between(fechaRegistro, ahora).toMinutes() >= slaMinutos;
    }
}
