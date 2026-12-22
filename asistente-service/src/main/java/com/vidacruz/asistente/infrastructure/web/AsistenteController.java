package com.vidacruz.asistente.infrastructure.web;

import com.vidacruz.asistente.domain.model.ConsultaClinica;
import com.vidacruz.asistente.domain.model.EstadoUrgencias;
import com.vidacruz.asistente.domain.port.in.ConsultarEstadoUrgenciasUseCase;
import com.vidacruz.asistente.domain.port.in.ConsultarProtocoloUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/asistente")
public class AsistenteController {

    private final ConsultarProtocoloUseCase consultarProtocolo;
    private final ConsultarEstadoUrgenciasUseCase consultarEstado;

    public AsistenteController(
            ConsultarProtocoloUseCase consultarProtocolo,
            ConsultarEstadoUrgenciasUseCase consultarEstado
    ) {
        this.consultarProtocolo = consultarProtocolo;
        this.consultarEstado = consultarEstado;
    }

    @PostMapping("/consulta")
    public Mono<ConsultaClinica> consulta(@Valid @RequestBody ConsultaRequest request) {
        return consultarProtocolo.consultar(request.pregunta());
    }

    @GetMapping("/estado-urgencias")
    public Mono<EstadoUrgencias> estado() {
        return consultarEstado.consultar();
    }

    public record ConsultaRequest(@NotBlank String pregunta) {
    }
}
