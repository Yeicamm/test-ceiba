package com.vidacruz.asistente.domain.port.out;

import com.vidacruz.asistente.domain.model.FragmentoProtocolo;
import reactor.core.publisher.Flux;

public interface ProtocoloRetrieverPort {
    Flux<FragmentoProtocolo> buscar(String pregunta);
}
