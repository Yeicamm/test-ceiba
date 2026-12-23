package com.vidacruz.asistente.infrastructure.config;

import com.vidacruz.asistente.application.ConsultarEstadoUrgenciasService;
import com.vidacruz.asistente.application.ConsultarProtocoloService;
import com.vidacruz.asistente.domain.port.in.ConsultarEstadoUrgenciasUseCase;
import com.vidacruz.asistente.domain.port.in.ConsultarProtocoloUseCase;
import com.vidacruz.asistente.domain.port.out.EstadoUrgenciasPort;
import com.vidacruz.asistente.domain.port.out.LlmPort;
import com.vidacruz.asistente.domain.port.out.ProtocoloRetrieverPort;
import com.vidacruz.asistente.domain.service.ValidadorRespuestaClinica;
import com.vidacruz.asistente.infrastructure.rag.CorpusProtocolos;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;

@Configuration
public class AsistenteConfig {

    @Bean
    ValidadorRespuestaClinica validadorRespuestaClinica() {
        return new ValidadorRespuestaClinica();
    }

    @Bean
    ConsultarProtocoloUseCase consultarProtocoloUseCase(
            ProtocoloRetrieverPort retriever,
            LlmPort llm,
            ValidadorRespuestaClinica validador
    ) {
        return new ConsultarProtocoloService(retriever, llm, validador);
    }

    @Bean
    ConsultarEstadoUrgenciasUseCase consultarEstadoUrgenciasUseCase(EstadoUrgenciasPort estado) {
        return new ConsultarEstadoUrgenciasService(estado);
    }

    @Bean
    VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    @Bean
    ApplicationRunner cargarCorpus(VectorStore vectorStore, CorpusProtocolos corpus) {
        return args -> {
            try {
                vectorStore.add(corpus.fragmentos().stream()
                        .map(fragmento -> new Document(
                                fragmento.contenido(),
                                Map.of("protocolo", fragmento.protocolo(), "seccion", fragmento.seccion())
                        ))
                        .toList());
            } catch (Exception ignored) {
                // El retriever lexico cubre el arranque si embeddings no estan disponibles.
            }
        };
    }

    @Bean
    CircuitBreaker llmCircuitBreaker() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(50)
                .slidingWindowSize(6)
                .waitDurationInOpenState(Duration.ofSeconds(20))
                .permittedNumberOfCallsInHalfOpenState(2)
                .build();
        return CircuitBreaker.of("llm", config);
    }
}
