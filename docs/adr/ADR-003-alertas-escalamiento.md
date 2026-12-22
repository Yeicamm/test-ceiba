# ADR-003: Alertas de escalamiento

## Contexto
RF-06 deja abierto el canal de alerta al equipo medico.

## Decision
Cuando un paciente se escala se publica `paciente_escalado` en `triaje.eventos` y se emite un log estructurado `ALERTA_CLINICA`. Cualquier consumidor operativo puede suscribirse al mismo evento.

## Consecuencias
No se acopla el triaje a correo, SMS o un proveedor externo. La alerta queda auditable y alineada con el bus de eventos.
