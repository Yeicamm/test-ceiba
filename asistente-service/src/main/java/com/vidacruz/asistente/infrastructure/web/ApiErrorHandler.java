package com.vidacruz.asistente.infrastructure.web;

import com.vidacruz.asistente.domain.exception.LlmNoDisponibleException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestControllerAdvice
public class ApiErrorHandler {

    @ExceptionHandler(LlmNoDisponibleException.class)
    public Mono<ResponseEntity<Map<String, String>>> llm(LlmNoDisponibleException ex) {
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "mensaje", ex.getMessage()
        )));
    }

    @ExceptionHandler({IllegalArgumentException.class, WebExchangeBindException.class})
    public Mono<ResponseEntity<Map<String, String>>> badRequest(Exception ex) {
        return Mono.just(ResponseEntity.badRequest().body(Map.of("mensaje", ex.getMessage())));
    }
}
