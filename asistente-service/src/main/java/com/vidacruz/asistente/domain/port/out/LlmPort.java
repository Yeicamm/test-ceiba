package com.vidacruz.asistente.domain.port.out;

import com.vidacruz.asistente.domain.model.ConsultaClinica;
import com.vidacruz.asistente.domain.model.FragmentoProtocolo;
import reactor.core.publisher.Mono;

import java.util.List;

public interface LlmPort {
    Mono<ConsultaClinica> responder(String pregunta, List<FragmentoProtocolo> contexto);
}
