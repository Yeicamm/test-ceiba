# ADR-001: Descomposicion en dos microservicios

## Contexto
El enunciado exige al menos dos servicios reactivos: triaje y asistente clinico. El triaje no puede depender de la disponibilidad del proveedor de IA.

## Decision
Se mantienen exactamente dos microservicios:
- `triage-service`: registro, clasificacion, estados, SLA, auditoria y reporte.
- `asistente-service`: RAG y vista de urgencias.

La integracion es asincrona por Kafka. El asistente no llama la API de triaje.

## Consecuencias
Un fallo del LLM o del asistente no detiene el registro ni el escalamiento. El costo es consistencia eventual en la vista de urgencias.
