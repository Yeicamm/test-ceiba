package com.vidacruz.triage.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistrarPacienteRequest(
        @NotBlank String nombreCompleto,
        @NotNull Integer edad,
        @NotNull Integer frecuenciaCardiaca,
        @NotNull Integer presionSistolica,
        @NotNull Integer presionDiastolica,
        @NotNull Integer spo2,
        @NotNull Double temperatura,
        @NotNull Integer dolor,
        @NotNull Integer gcs,
        @NotBlank String quejaPrincipal
) {
}
