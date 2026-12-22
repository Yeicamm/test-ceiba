package com.vidacruz.triage.infrastructure.web;

import com.vidacruz.triage.domain.exception.ValidacionException;
import com.vidacruz.triage.domain.model.EstadoPaciente;
import com.vidacruz.triage.domain.model.SignosVitales;
import com.vidacruz.triage.domain.port.in.CambiarEstadoUseCase;
import com.vidacruz.triage.domain.port.in.ConsultarPacienteUseCase;
import com.vidacruz.triage.domain.port.in.ConsultarReporteUseCase;
import com.vidacruz.triage.domain.port.in.RegistrarPacienteUseCase;
import com.vidacruz.triage.domain.port.out.ReporteOperacionPort;
import com.vidacruz.triage.infrastructure.web.dto.CambiarEstadoRequest;
import com.vidacruz.triage.infrastructure.web.dto.PacienteResponse;
import com.vidacruz.triage.infrastructure.web.dto.RegistrarPacienteRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/triage")
public class TriageController {

    private final RegistrarPacienteUseCase registrarPaciente;
    private final CambiarEstadoUseCase cambiarEstado;
    private final ConsultarPacienteUseCase consultarPaciente;
    private final ConsultarReporteUseCase consultarReporte;
    private final Clock clock;

    public TriageController(
            RegistrarPacienteUseCase registrarPaciente,
            CambiarEstadoUseCase cambiarEstado,
            ConsultarPacienteUseCase consultarPaciente,
            ConsultarReporteUseCase consultarReporte,
            Clock clock
    ) {
        this.registrarPaciente = registrarPaciente;
        this.cambiarEstado = cambiarEstado;
        this.consultarPaciente = consultarPaciente;
        this.consultarReporte = consultarReporte;
        this.clock = clock;
    }

    @PostMapping("/pacientes")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<PacienteResponse> registrar(@Valid @RequestBody RegistrarPacienteRequest request) {
        SignosVitales signos = new SignosVitales(
                request.frecuenciaCardiaca(),
                request.presionSistolica(),
                request.presionDiastolica(),
                request.spo2(),
                request.temperatura(),
                request.dolor(),
                request.gcs()
        );
        return registrarPaciente.registrar(request.nombreCompleto(), request.edad(), signos, request.quejaPrincipal())
                .map(PacienteResponse::registro);
    }

    @PatchMapping("/pacientes/{id}/estado")
    public Mono<PacienteResponse> cambiarEstado(@PathVariable("id") UUID id, @Valid @RequestBody CambiarEstadoRequest request) {
        EstadoPaciente estado;
        try {
            estado = EstadoPaciente.valueOf(request.estado());
        } catch (IllegalArgumentException ex) {
            return Mono.error(new ValidacionException("estado", "estado debe ser REGISTRADO, EN_CONSULTA o ALTA"));
        }
        return cambiarEstado.cambiar(id, estado).map(paciente -> PacienteResponse.from(paciente, clock.instant()));
    }

    @GetMapping("/pacientes/{id}")
    public Mono<PacienteResponse> consultar(@PathVariable("id") UUID id) {
        return consultarPaciente.consultar(id).map(paciente -> PacienteResponse.from(paciente, clock.instant()));
    }

    @GetMapping("/reportes/operacion")
    public Flux<ReporteOperacionPort.ReporteHora> reporte(
            @RequestParam("desde") Instant desde,
            @RequestParam("hasta") Instant hasta
    ) {
        return consultarReporte.consultar(desde, hasta);
    }
}
