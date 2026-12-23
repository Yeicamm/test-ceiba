CREATE TABLE IF NOT EXISTS pacientes (
    id UUID PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    edad INT NOT NULL,
    frecuencia_cardiaca INT NOT NULL,
    presion_sistolica INT NOT NULL,
    presion_diastolica INT NOT NULL,
    spo2 INT NOT NULL,
    temperatura NUMERIC(4,1) NOT NULL,
    dolor INT NOT NULL,
    gcs INT NOT NULL,
    queja_principal TEXT NOT NULL,
    nivel VARCHAR(20) NOT NULL,
    sla_minutos INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    escalado BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_registro TIMESTAMPTZ NOT NULL,
    fecha_estado_actual TIMESTAMPTZ NOT NULL,
    fecha_entrada_consulta TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS auditoria_clinica (
    id UUID PRIMARY KEY,
    timestamp TIMESTAMPTZ NOT NULL,
    paciente_id UUID NOT NULL,
    estado_anterior VARCHAR(30),
    estado_nuevo VARCHAR(30) NOT NULL,
    tipo_evento VARCHAR(40) NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_pacientes_estado_escalado ON pacientes (estado, escalado);
CREATE INDEX IF NOT EXISTS idx_pacientes_fecha_registro ON pacientes (fecha_registro);
CREATE INDEX IF NOT EXISTS idx_auditoria_paciente ON auditoria_clinica (paciente_id);
