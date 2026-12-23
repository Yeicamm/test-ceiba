package com.vidacruz.asistente.infrastructure.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vidacruz.asistente.domain.model.EventoTriage;
import com.vidacruz.asistente.domain.port.out.EstadoUrgenciasPort;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.core.Disposable;
import reactor.kafka.receiver.KafkaReceiver;
import reactor.kafka.receiver.ReceiverOptions;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class TriageEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(TriageEventConsumer.class);

    private final EstadoUrgenciasPort estadoUrgencias;
    private final ObjectMapper objectMapper;
    private final String bootstrapServers;
    private final String topic;
    private final String groupId;
    private Disposable subscription;

    public TriageEventConsumer(
            EstadoUrgenciasPort estadoUrgencias,
            ObjectMapper objectMapper,
            @Value("${asistente.kafka.bootstrap-servers}") String bootstrapServers,
            @Value("${asistente.kafka.topic}") String topic,
            @Value("${asistente.kafka.group-id}") String groupId
    ) {
        this.estadoUrgencias = estadoUrgencias;
        this.objectMapper = objectMapper;
        this.bootstrapServers = bootstrapServers;
        this.topic = topic;
        this.groupId = groupId;
    }

    @PostConstruct
    public void iniciar() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        ReceiverOptions<String, String> options = ReceiverOptions.<String, String>create(props)
                .subscription(List.of(topic));
        subscription = KafkaReceiver.create(options)
                .receive()
                .concatMap(record -> parse(record.value())
                        .flatMap(estadoUrgencias::aplicar)
                        .doOnSuccess(ignored -> record.receiverOffset().acknowledge())
                        .onErrorResume(error -> {
                            log.error("No se pudo procesar evento de triage", error);
                            return record.receiverOffset().commit();
                        }))
                .subscribe();
    }

    private reactor.core.publisher.Mono<EventoTriage> parse(String payload) {
        return reactor.core.publisher.Mono.fromCallable(() -> {
            JsonNode node = objectMapper.readTree(payload);
            return new EventoTriage(
                    text(node, "eventId"),
                    text(node, "tipo"),
                    text(node, "pacienteId"),
                    text(node, "nivel"),
                    text(node, "estado"),
                    node.path("escalado").asBoolean(false)
            );
        });
    }

    private String text(JsonNode node, String field) {
        return node.path(field).asText(null);
    }

    @PreDestroy
    public void detener() {
        if (subscription != null) {
            subscription.dispose();
        }
    }
}
