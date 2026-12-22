package com.vidacruz.triage.infrastructure.config;

import com.vidacruz.triage.application.CambiarEstadoService;
import com.vidacruz.triage.application.ConsultarPacienteService;
import com.vidacruz.triage.application.ConsultarReporteService;
import com.vidacruz.triage.application.EscalarPacientesService;
import com.vidacruz.triage.application.RegistrarPacienteService;
import com.vidacruz.triage.domain.model.NivelTriage;
import com.vidacruz.triage.domain.port.in.CambiarEstadoUseCase;
import com.vidacruz.triage.domain.port.in.ConsultarPacienteUseCase;
import com.vidacruz.triage.domain.port.in.ConsultarReporteUseCase;
import com.vidacruz.triage.domain.port.in.EscalarPacientesUseCase;
import com.vidacruz.triage.domain.port.in.RegistrarPacienteUseCase;
import com.vidacruz.triage.domain.port.out.AlertaEscalamientoPort;
import com.vidacruz.triage.domain.port.out.AuditoriaRepositoryPort;
import com.vidacruz.triage.domain.port.out.EventoPublisherPort;
import com.vidacruz.triage.domain.port.out.PacienteRepositoryPort;
import com.vidacruz.triage.domain.port.out.ReporteOperacionPort;
import com.vidacruz.triage.domain.service.ClasificadorTriage;
import com.vidacruz.triage.domain.service.MaquinaEstados;
import com.vidacruz.triage.domain.service.ValidadorPaciente;
import io.micrometer.core.instrument.MeterRegistry;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import reactor.kafka.sender.KafkaSender;
import reactor.kafka.sender.SenderOptions;

import java.time.Clock;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableScheduling
public class TriageConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    ValidadorPaciente validadorPaciente() {
        return new ValidadorPaciente();
    }

    @Bean
    ClasificadorTriage clasificadorTriage() {
        return new ClasificadorTriage();
    }

    @Bean
    MaquinaEstados maquinaEstados() {
        return new MaquinaEstados();
    }

    @Bean
    Map<NivelTriage, Integer> slaPorNivel(
            @Value("${triage.sla.minutos.CRITICO}") int critico,
            @Value("${triage.sla.minutos.URGENTE}") int urgente,
            @Value("${triage.sla.minutos.URGENTE_2}") int urgente2,
            @Value("${triage.sla.minutos.NO_URGENTE}") int noUrgente,
            @Value("${triage.sla.minutos.NO_URGENTE_2}") int noUrgente2
    ) {
        Map<NivelTriage, Integer> sla = new EnumMap<>(NivelTriage.class);
        sla.put(NivelTriage.CRITICO, critico);
        sla.put(NivelTriage.URGENTE, urgente);
        sla.put(NivelTriage.URGENTE_2, urgente2);
        sla.put(NivelTriage.NO_URGENTE, noUrgente);
        sla.put(NivelTriage.NO_URGENTE_2, noUrgente2);
        return sla;
    }

    @Bean
    RegistrarPacienteUseCase registrarPacienteUseCase(
            ValidadorPaciente validador,
            ClasificadorTriage clasificador,
            PacienteRepositoryPort pacientes,
            AuditoriaRepositoryPort auditoria,
            EventoPublisherPort eventos,
            Map<NivelTriage, Integer> slaPorNivel,
            MeterRegistry meterRegistry,
            Clock clock
    ) {
        return new RegistrarPacienteService(validador, clasificador, pacientes, auditoria, eventos, slaPorNivel, meterRegistry, clock);
    }

    @Bean
    CambiarEstadoUseCase cambiarEstadoUseCase(
            PacienteRepositoryPort pacientes,
            AuditoriaRepositoryPort auditoria,
            EventoPublisherPort eventos,
            MaquinaEstados maquinaEstados,
            Clock clock
    ) {
        return new CambiarEstadoService(pacientes, auditoria, eventos, maquinaEstados, clock);
    }

    @Bean
    ConsultarPacienteUseCase consultarPacienteUseCase(PacienteRepositoryPort pacientes) {
        return new ConsultarPacienteService(pacientes);
    }

    @Bean
    EscalarPacientesUseCase escalarPacientesUseCase(
            PacienteRepositoryPort pacientes,
            AuditoriaRepositoryPort auditoria,
            EventoPublisherPort eventos,
            AlertaEscalamientoPort alertas,
            MeterRegistry meterRegistry,
            Clock clock
    ) {
        return new EscalarPacientesService(pacientes, auditoria, eventos, alertas, meterRegistry, clock);
    }

    @Bean
    ConsultarReporteUseCase consultarReporteUseCase(ReporteOperacionPort reportes) {
        return new ConsultarReporteService(reportes);
    }

    @Bean
    KafkaSender<String, String> kafkaSender(@Value("${triage.kafka.bootstrap-servers}") String bootstrapServers) {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        return KafkaSender.create(SenderOptions.create(props));
    }

}
