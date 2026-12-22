package com.vidacruz.triage.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CambiarEstadoRequest(@NotBlank String estado) {
}
