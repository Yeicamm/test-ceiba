package com.vidacruz.triage.infrastructure.alert;

import com.vidacruz.triage.domain.model.Paciente;
import com.vidacruz.triage.domain.port.out.AlertaEscalamientoPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class AlertaEscalamientoAdapter implements AlertaEscalamientoPort {

    private static final Logger log = LoggerFactory.getLogger(AlertaEscalamientoAdapter.class);

    @Override
    public Mono<Void> alertar(Paciente paciente) {
        return Mono.fromRunnable(() -> log.warn(
                "ALERTA_CLINICA paciente escalado id={} nivel={} slaMinutos={} queja={}",
                paciente.id(),
                paciente.nivel(),
                paciente.slaMinutos(),
                paciente.quejaPrincipal()
        ));
    }
}
