package com.vidacruz.triage.infrastructure.scheduler;

import com.vidacruz.triage.domain.port.in.EscalarPacientesUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SlaScheduler {

    private static final Logger log = LoggerFactory.getLogger(SlaScheduler.class);
    private final EscalarPacientesUseCase escalarPacientes;

    public SlaScheduler(EscalarPacientesUseCase escalarPacientes) {
        this.escalarPacientes = escalarPacientes;
    }

    @Scheduled(fixedDelayString = "${triage.sla.intervalo-ms}")
    public void evaluar() {
        escalarPacientes.evaluarSla()
                .subscribe(
                        total -> {
                            if (total > 0) {
                                log.info("Pacientes escalados en ciclo SLA: {}", total);
                            }
                        },
                        error -> log.error("Fallo la evaluacion de SLA", error)
                );
    }
}
