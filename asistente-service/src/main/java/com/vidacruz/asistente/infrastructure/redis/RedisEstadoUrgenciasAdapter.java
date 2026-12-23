package com.vidacruz.asistente.infrastructure.redis;

import com.vidacruz.asistente.domain.model.EstadoUrgencias;
import com.vidacruz.asistente.domain.model.EventoTriage;
import com.vidacruz.asistente.domain.port.out.EstadoUrgenciasPort;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class RedisEstadoUrgenciasAdapter implements EstadoUrgenciasPort {

    private static final List<String> NIVELES = List.of("CRITICO", "URGENTE", "URGENTE_2", "NO_URGENTE", "NO_URGENTE_2");
    private static final String PACIENTE_PREFIX = "urgencia:paciente:";
    private static final String EVENTO_PREFIX = "urgencia:evento:";

    private final ReactiveStringRedisTemplate redis;

    public RedisEstadoUrgenciasAdapter(ReactiveStringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public Mono<Void> aplicar(EventoTriage evento) {
        return redis.opsForValue().setIfAbsent(EVENTO_PREFIX + evento.eventId(), "1")
                .flatMap(nuevo -> {
                    if (!Boolean.TRUE.equals(nuevo)) {
                        return Mono.empty();
                    }
                    String key = PACIENTE_PREFIX + evento.pacienteId();
                    if ("ALTA".equals(evento.estado()) || "paciente_alta".equals(evento.tipo())) {
                        return redis.delete(key).then();
                    }
                    String valor = evento.nivel() + "|" + evento.estado();
                    return redis.opsForValue().set(key, valor).then();
                });
    }

    @Override
    public Mono<EstadoUrgencias> consultar() {
        return redis.keys(PACIENTE_PREFIX + "*")
                .flatMap(key -> redis.opsForValue().get(key))
                .collectList()
                .map(valores -> {
                    Map<String, Long> conteo = new LinkedHashMap<>();
                    NIVELES.forEach(nivel -> conteo.put(nivel, 0L));
                    for (String valor : valores) {
                        if (valor == null) {
                            continue;
                        }
                        String nivel = valor.split("\\|")[0];
                        conteo.computeIfPresent(nivel, (k, v) -> v + 1);
                    }
                    long total = conteo.values().stream().mapToLong(Long::longValue).sum();
                    return new EstadoUrgencias(conteo, total);
                });
    }
}
