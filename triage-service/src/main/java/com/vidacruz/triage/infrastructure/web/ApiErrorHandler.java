package com.vidacruz.triage.infrastructure.web;

import com.vidacruz.triage.domain.exception.PacienteNoEncontradoException;
import com.vidacruz.triage.domain.exception.TransicionInvalidaException;
import com.vidacruz.triage.domain.exception.ValidacionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestControllerAdvice
public class ApiErrorHandler {

    @ExceptionHandler(ValidacionException.class)
    public Mono<ResponseEntity<Map<String, String>>> validacion(ValidacionException ex) {
        return Mono.just(ResponseEntity.badRequest().body(Map.of(
                "campo", ex.campo(),
                "mensaje", ex.getMessage()
        )));
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<Map<String, String>>> bind(WebExchangeBindException ex) {
        String campo = ex.getFieldError() != null ? ex.getFieldError().getField() : "request";
        String mensaje = ex.getFieldError() != null ? ex.getFieldError().getDefaultMessage() : "Solicitud invalida";
        return Mono.just(ResponseEntity.badRequest().body(Map.of("campo", campo, "mensaje", mensaje)));
    }

    @ExceptionHandler(TransicionInvalidaException.class)
    public Mono<ResponseEntity<Map<String, String>>> conflicto(TransicionInvalidaException ex) {
        return Mono.just(ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("mensaje", ex.getMessage())));
    }

    @ExceptionHandler(PacienteNoEncontradoException.class)
    public Mono<ResponseEntity<Map<String, String>>> noEncontrado(PacienteNoEncontradoException ex) {
        return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", ex.getMessage())));
    }
}
