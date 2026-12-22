package com.vidacruz.asistente.domain.model;

import java.util.Map;

public record EstadoUrgencias(Map<String, Long> activosPorNivel, long totalActivos) {
}
