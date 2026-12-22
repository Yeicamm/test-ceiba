package com.vidacruz.triage.infrastructure.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vidacruz.triage.domain.model.EventoTriage;
import com.vidacruz.triage.domain.port.out.EventoPublisherPort;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.kafka.sender.KafkaSender;
import reactor.kafka.sender.SenderRecord;

@Component
public class KafkaEventoPublisherAdapter implements EventoPublisherPort {

    private final KafkaSender<String, String> sender;
    private final ObjectMapper objectMapper;
    private final String topic;

    public KafkaEventoPublisherAdapter(
            KafkaSender<String, String> sender,
            ObjectMapper objectMapper,
            @Value("${triage.kafka.topic}") String topic
    ) {
        this.sender = sender;
        this.objectMapper = objectMapper;
        this.topic = topic;
    }

    @Override
    public Mono<Void> publicar(EventoTriage evento) {
        return Mono.fromCallable(() -> objectMapper.writeValueAsString(evento))
                .flatMap(payload -> sender.send(Mono.just(
                        SenderRecord.create(new ProducerRecord<>(topic, evento.pacienteId().toString(), payload), evento.eventId())
                )).then())
                .onErrorMap(JsonProcessingException.class, error -> new IllegalStateException("No se pudo serializar el evento", error));
    }
}
