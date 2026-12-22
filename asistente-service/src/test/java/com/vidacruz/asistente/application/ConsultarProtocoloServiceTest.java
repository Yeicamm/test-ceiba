package com.vidacruz.asistente.application;

import com.vidacruz.asistente.domain.model.ConsultaClinica;
import com.vidacruz.asistente.domain.model.FragmentoProtocolo;
import com.vidacruz.asistente.domain.model.FuenteProtocolo;
import com.vidacruz.asistente.domain.port.out.LlmPort;
import com.vidacruz.asistente.domain.port.out.ProtocoloRetrieverPort;
import com.vidacruz.asistente.domain.service.ValidadorRespuestaClinica;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

class ConsultarProtocoloServiceTest {

    @Test
    void respondeCrisisHipertensivaConCita() {
        ConsultarProtocoloService service = servicio(
                pregunta -> Flux.just(new FragmentoProtocolo(
                        "PROTO-001",
                        "Medidas iniciales",
                        "Reconfirmar la presion tras 5 minutos de reposo."
                )),
                (pregunta, contexto) -> Mono.just(new ConsultaClinica(
                        "Reconfirmar la presion tras 5 minutos de reposo.",
                        List.of(new FuenteProtocolo("PROTO-001", "Medidas iniciales"))
                ))
        );

        StepVerifier.create(service.consultar("Cuales son las medidas iniciales ante una crisis hipertensiva?"))
                .assertNext(respuesta -> {
                    org.junit.jupiter.api.Assertions.assertTrue(respuesta.respuesta().contains("5 minutos"));
                    org.junit.jupiter.api.Assertions.assertEquals("PROTO-001", respuesta.fuentes().getFirst().protocolo());
                })
                .verifyComplete();
    }

    @Test
    void respondeSepsisConCita() {
        ConsultarProtocoloService service = servicio(
                pregunta -> Flux.just(new FragmentoProtocolo(
                        "PROTO-002",
                        "Acciones iniciales",
                        "Antibiotico de amplio espectro en la primera hora."
                )),
                (pregunta, contexto) -> Mono.just(new ConsultaClinica(
                        "El primer antibiotico se administra en la primera hora.",
                        List.of(new FuenteProtocolo("PROTO-002", "Acciones iniciales"))
                ))
        );

        StepVerifier.create(service.consultar("Cuando se administra el primer antibiotico en sepsis?"))
                .assertNext(respuesta -> org.junit.jupiter.api.Assertions.assertEquals("PROTO-002", respuesta.fuentes().getFirst().protocolo()))
                .verifyComplete();
    }

    @Test
    void sinCoincidenciaNoGeneraContenidoClinico() {
        ConsultarProtocoloService service = servicio(
                pregunta -> Flux.empty(),
                (pregunta, contexto) -> Mono.error(new IllegalStateException("El LLM no debe invocarse"))
        );

        StepVerifier.create(service.consultar("Cual es el tratamiento de primera linea para la diabetes tipo 2?"))
                .assertNext(respuesta -> {
                    org.junit.jupiter.api.Assertions.assertEquals(
                            "No existe protocolo disponible para esta pregunta.",
                            respuesta.respuesta()
                    );
                    org.junit.jupiter.api.Assertions.assertTrue(respuesta.fuentes().isEmpty());
                })
                .verifyComplete();
    }

    @Test
    void siElLlmNoEstaDisponibleRespondeConCorpus() {
        ConsultarProtocoloService service = servicio(
                pregunta -> Flux.just(new FragmentoProtocolo(
                        "PROTO-001",
                        "Medidas iniciales",
                        "Reconfirmar la presion tras 5 minutos de reposo."
                )),
                (pregunta, contexto) -> Mono.error(new com.vidacruz.asistente.domain.exception.LlmNoDisponibleException(
                        "El proveedor de IA no esta disponible. El asistente opera en modo degradado."
                ))
        );

        StepVerifier.create(service.consultar("crisis hipertensiva"))
                .assertNext(respuesta -> {
                    org.junit.jupiter.api.Assertions.assertTrue(respuesta.respuesta().contains("5 minutos"));
                    org.junit.jupiter.api.Assertions.assertEquals("PROTO-001", respuesta.fuentes().getFirst().protocolo());
                })
                .verifyComplete();
    }

    @Test
    void siElModeloCitaFuenteInexistenteSeReemplazaPorContenidoDelCorpus() {
        ConsultarProtocoloService service = servicio(
                pregunta -> Flux.just(new FragmentoProtocolo("PROTO-001", "Medidas iniciales", "No reducir mas de un 25%.")),
                (pregunta, contexto) -> Mono.just(new ConsultaClinica(
                        "Usar un farmaco inventado",
                        List.of(new FuenteProtocolo("PROTO-999", "Inventada"))
                ))
        );

        StepVerifier.create(service.consultar("crisis hipertensiva"))
                .assertNext(respuesta -> {
                    org.junit.jupiter.api.Assertions.assertEquals("PROTO-001", respuesta.fuentes().getFirst().protocolo());
                    org.junit.jupiter.api.Assertions.assertFalse(respuesta.respuesta().contains("inventado"));
                })
                .verifyComplete();
    }

    private ConsultarProtocoloService servicio(ProtocoloRetrieverPort retriever, LlmPort llm) {
        return new ConsultarProtocoloService(retriever, llm, new ValidadorRespuestaClinica());
    }
}
