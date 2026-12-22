package com.vidacruz.triage.application;

import com.vidacruz.triage.domain.exception.ValidacionException;
import com.vidacruz.triage.domain.port.in.ConsultarReporteUseCase;
import com.vidacruz.triage.domain.port.out.ReporteOperacionPort;
import reactor.core.publisher.Flux;

import java.time.Instant;

public class ConsultarReporteService implements ConsultarReporteUseCase {

    private final ReporteOperacionPort reportes;

    public ConsultarReporteService(ReporteOperacionPort reportes) {
        this.reportes = reportes;
    }

    @Override
    public Flux<ReporteOperacionPort.ReporteHora> consultar(Instant desde, Instant hasta) {
        if (desde == null || hasta == null || !desde.isBefore(hasta)) {
            return Flux.error(new ValidacionException("rango", "desde y hasta deben ser fechas ISO 8601 y desde < hasta"));
        }
        return reportes.consultar(desde, hasta);
    }
}
