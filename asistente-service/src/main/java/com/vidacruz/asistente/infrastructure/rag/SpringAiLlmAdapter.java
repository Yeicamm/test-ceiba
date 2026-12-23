package com.vidacruz.asistente.infrastructure.rag;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vidacruz.asistente.domain.exception.LlmNoDisponibleException;
import com.vidacruz.asistente.domain.model.ConsultaClinica;
import com.vidacruz.asistente.domain.model.FragmentoProtocolo;
import com.vidacruz.asistente.domain.model.FuenteProtocolo;
import com.vidacruz.asistente.domain.port.out.LlmPort;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class SpringAiLlmAdapter implements LlmPort {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;
    private final CircuitBreaker circuitBreaker;
    private final Timer llmTimer;

    public SpringAiLlmAdapter(
            ChatClient.Builder chatClientBuilder,
            ObjectMapper objectMapper,
            CircuitBreaker circuitBreaker,
            MeterRegistry meterRegistry
    ) {
        this.chatClient = chatClientBuilder.build();
        this.objectMapper = objectMapper;
        this.circuitBreaker = circuitBreaker;
        this.llmTimer = meterRegistry.timer("asistente.llm.latencia");
    }

    @Override
    public Mono<ConsultaClinica> responder(String pregunta, List<FragmentoProtocolo> contexto) {
        return Mono.fromCallable(() -> llmTimer.record(() -> invocar(pregunta, contexto)))
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(Duration.ofSeconds(15))
                .transformDeferred(CircuitBreakerOperator.of(circuitBreaker))
                .onErrorMap(error -> new LlmNoDisponibleException(
                        "El proveedor de IA no esta disponible. El asistente opera en modo degradado."
                ));
    }

    private ConsultaClinica invocar(String pregunta, List<FragmentoProtocolo> contexto) {
        String contextoTexto = contexto.stream()
                .map(fragmento -> fragmento.protocolo() + " | " + fragmento.seccion() + " | " + fragmento.contenido())
                .collect(Collectors.joining("\n"));
        String prompt = """
                Eres un asistente clinico. Responde SOLO con el corpus entregado.
                No inventes tratamientos ni protocolos.
                Devuelve exclusivamente JSON con esta forma:
                {"respuesta":"...","fuentes":[{"protocolo":"PROTO-XXX","seccion":"..."}]}
                Si el corpus no alcanza, responde exactamente:
                {"respuesta":"No existe protocolo disponible para esta pregunta.","fuentes":[]}

                Corpus:
                %s

                Pregunta:
                %s
                """.formatted(contextoTexto, pregunta);
        String contenido = chatClient.prompt().user(prompt).call().content();
        try {
            String json = extraerJson(contenido);
            LlmPayload payload = objectMapper.readValue(json, LlmPayload.class);
            List<FuenteProtocolo> fuentes = payload.fuentes() == null ? List.of() : payload.fuentes();
            return new ConsultaClinica(payload.respuesta(), fuentes);
        } catch (Exception ex) {
            FragmentoProtocolo primero = contexto.getFirst();
            return new ConsultaClinica(
                    primero.contenido(),
                    List.of(new FuenteProtocolo(primero.protocolo(), primero.seccion()))
            );
        }
    }

    private String extraerJson(String contenido) {
        int inicio = contenido.indexOf('{');
        int fin = contenido.lastIndexOf('}');
        if (inicio < 0 || fin <= inicio) {
            throw new IllegalArgumentException("Respuesta del LLM sin JSON");
        }
        return contenido.substring(inicio, fin + 1);
    }

    private record LlmPayload(String respuesta, List<FuenteProtocolo> fuentes) {
    }
}
