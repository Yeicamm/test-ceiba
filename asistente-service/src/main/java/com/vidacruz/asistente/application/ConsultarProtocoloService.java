package com.vidacruz.asistente.application;

import com.vidacruz.asistente.domain.exception.LlmNoDisponibleException;
import com.vidacruz.asistente.domain.model.ConsultaClinica;
import com.vidacruz.asistente.domain.model.FragmentoProtocolo;
import com.vidacruz.asistente.domain.model.FuenteProtocolo;
import com.vidacruz.asistente.domain.port.in.ConsultarProtocoloUseCase;
import com.vidacruz.asistente.domain.port.out.LlmPort;
import com.vidacruz.asistente.domain.port.out.ProtocoloRetrieverPort;
import com.vidacruz.asistente.domain.service.ValidadorRespuestaClinica;
import reactor.core.publisher.Mono;

import java.util.List;

public class ConsultarProtocoloService implements ConsultarProtocoloUseCase {

    private final ProtocoloRetrieverPort retriever;
    private final LlmPort llm;
    private final ValidadorRespuestaClinica validador;

    public ConsultarProtocoloService(
            ProtocoloRetrieverPort retriever,
            LlmPort llm,
            ValidadorRespuestaClinica validador
    ) {
        this.retriever = retriever;
        this.llm = llm;
        this.validador = validador;
    }

    private ConsultaClinica respuestaDesdeCorpus(List<FragmentoProtocolo> fragmentos) {
        FragmentoProtocolo primero = fragmentos.getFirst();
        return new ConsultaClinica(
                primero.contenido(),
                List.of(new FuenteProtocolo(primero.protocolo(), primero.seccion()))
        );
    }

    @Override
    public Mono<ConsultaClinica> consultar(String pregunta) {
        if (pregunta == null || pregunta.isBlank()) {
            return Mono.error(new IllegalArgumentException("pregunta es obligatoria"));
        }
        return retriever.buscar(pregunta)
                .collectList()
                .flatMap(fragmentos -> {
                    if (fragmentos.isEmpty()) {
                        return Mono.just(ConsultaClinica.sinProtocolo());
                    }
                    return llm.responder(pregunta, fragmentos)
                            .map(respuesta -> validador.validar(respuesta, fragmentos))
                            .onErrorResume(LlmNoDisponibleException.class, error ->
                                    Mono.just(validador.validar(respuestaDesdeCorpus(fragmentos), fragmentos)));
                });
    }
}
