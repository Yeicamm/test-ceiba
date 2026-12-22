package com.vidacruz.asistente.domain.port.in;

import com.vidacruz.asistente.domain.model.ConsultaClinica;
import reactor.core.publisher.Mono;

public interface ConsultarProtocoloUseCase {
    Mono<ConsultaClinica> consultar(String pregunta);
}
