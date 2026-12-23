package com.vidacruz.triage.infrastructure.persistence;

import com.vidacruz.triage.domain.port.out.ReporteOperacionPort;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.time.Instant;

@Component
public class ReporteOperacionAdapter implements ReporteOperacionPort {

    private static final String SQL = """
            WITH base AS (
                SELECT
                    date_trunc('hour', fecha_registro) AS hora,
                    nivel,
                    CASE
                        WHEN fecha_entrada_consulta IS NOT NULL
                        THEN EXTRACT(EPOCH FROM (fecha_entrada_consulta - fecha_registro)) / 60.0
                    END AS espera_minutos
                FROM pacientes
                WHERE fecha_registro >= :desde
                  AND fecha_registro < :hasta
            ),
            ranked AS (
                SELECT
                    hora,
                    nivel,
                    espera_minutos,
                    ROW_NUMBER() OVER (PARTITION BY hora ORDER BY espera_minutos NULLS LAST, nivel) AS orden_espera,
                    RANK() OVER (PARTITION BY hora ORDER BY espera_minutos DESC NULLS LAST) AS ranking_espera
                FROM base
            )
            SELECT
                hora,
                COUNT(*) AS total_registrados,
                COUNT(*) FILTER (WHERE nivel = 'CRITICO') AS critico,
                COUNT(*) FILTER (WHERE nivel = 'URGENTE') AS urgente,
                COUNT(*) FILTER (WHERE nivel = 'URGENTE_2') AS urgente_2,
                COUNT(*) FILTER (WHERE nivel = 'NO_URGENTE') AS no_urgente,
                COUNT(*) FILTER (WHERE nivel = 'NO_URGENTE_2') AS no_urgente_2,
                AVG(espera_minutos) AS promedio_espera,
                percentile_cont(0.95) WITHIN GROUP (ORDER BY espera_minutos) AS p95_espera
            FROM ranked
            GROUP BY hora
            ORDER BY hora
            """;

    private final DatabaseClient databaseClient;

    public ReporteOperacionAdapter(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    @Override
    public Flux<ReporteHora> consultar(Instant desde, Instant hasta) {
        return databaseClient.sql(SQL)
                .bind("desde", desde)
                .bind("hasta", hasta)
                .map((row, metadata) -> new ReporteHora(
                        row.get("hora", Instant.class),
                        value(row.get("total_registrados", Long.class)),
                        value(row.get("critico", Long.class)),
                        value(row.get("urgente", Long.class)),
                        value(row.get("urgente_2", Long.class)),
                        value(row.get("no_urgente", Long.class)),
                        value(row.get("no_urgente_2", Long.class)),
                        row.get("promedio_espera", Double.class),
                        row.get("p95_espera", Double.class)
                ))
                .all();
    }

    private long value(Long number) {
        return number == null ? 0L : number;
    }
}
