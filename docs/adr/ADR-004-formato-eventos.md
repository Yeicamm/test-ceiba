# ADR-004: Formato de mensajes Kafka

## Contexto
El formato de `triaje.eventos` es libre y debe documentarse.

## Decision
Se usa JSON UTF-8 con campos: `eventId`, `tipo`, `ocurridoEn`, `pacienteId`, `nivel`, `estado`, `slaMinutos`, `escalado`.

Tipos: `paciente_registrado`, `paciente_en_consulta`, `paciente_alta`, `paciente_escalado`.

## Consecuencias
JSON es legible para depuracion y suficiente para el volumen de la prueba. El `eventId` permite consumo idempotente en Redis.
