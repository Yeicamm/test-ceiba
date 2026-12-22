package com.vidacruz.triage.domain.port.out;

import reactor.core.publisher.Flux;

import java.time.Instant;

public interface ReporteOperacionPort {
    Flux<ReporteHora> consultar(Instant desde, Instant hasta);

    record ReporteHora(
            Instant hora,
            long totalRegistrados,
            long critico,
            long urgente,
            long urgente2,
            long noUrgente,
            long noUrgente2,
            Double tiempoPromedioEsperaMinutos,
            Double p95EsperaMinutos
    ) {
    }
}
