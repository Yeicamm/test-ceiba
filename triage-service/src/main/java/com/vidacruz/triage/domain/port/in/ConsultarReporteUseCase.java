package com.vidacruz.triage.domain.port.in;

import com.vidacruz.triage.domain.port.out.ReporteOperacionPort;
import reactor.core.publisher.Flux;

import java.time.Instant;

public interface ConsultarReporteUseCase {
    Flux<ReporteOperacionPort.ReporteHora> consultar(Instant desde, Instant hasta);
}
