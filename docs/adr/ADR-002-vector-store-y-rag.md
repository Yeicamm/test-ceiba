# ADR-002: Vector store en memoria y RAG con citas

## Contexto
El asistente debe responder solo con el corpus oficial y citar la fuente. El vector store es de libre eleccion.

## Decision
Se usa Spring AI con `SimpleVectorStore` en memoria, cargado al arranque desde `protocolos.json`. Si embeddings no estan disponibles, el retriever aplica coincidencia lexica sobre el mismo corpus. Si no hay fragmento relevante, no se invoca el LLM y se responde que no existe protocolo. Si el LLM no esta disponible, se responde con el fragmento recuperado y su cita.

## Consecuencias
El arranque es simple y reproducible para la prueba. El corpus es pequeno, por lo que memoria es suficiente. Un reinicio reconstruye el indice.
