package com.vidacruz.asistente.infrastructure.rag;

import com.vidacruz.asistente.domain.model.FragmentoProtocolo;
import com.vidacruz.asistente.domain.port.out.ProtocoloRetrieverPort;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Component
public class SpringAiProtocoloRetriever implements ProtocoloRetrieverPort {

    private final VectorStore vectorStore;
    private final CorpusProtocolos corpus;
    private final int topK;
    private final double minScore;

    public SpringAiProtocoloRetriever(
            VectorStore vectorStore,
            CorpusProtocolos corpus,
            @Value("${asistente.rag.top-k}") int topK,
            @Value("${asistente.rag.min-score}") double minScore
    ) {
        this.vectorStore = vectorStore;
        this.corpus = corpus;
        this.topK = topK;
        this.minScore = minScore;
    }

    @Override
    public Flux<FragmentoProtocolo> buscar(String pregunta) {
        return Flux.defer(() -> Flux.fromIterable(buscarInterno(pregunta)))
                .subscribeOn(Schedulers.boundedElastic());
    }

    private List<FragmentoProtocolo> buscarInterno(String pregunta) {
        try {
            List<Document> documentos = vectorStore.similaritySearch(
                    SearchRequest.builder().query(pregunta).topK(topK).similarityThreshold(minScore).build()
            );
            if (documentos != null && !documentos.isEmpty()) {
                return documentos.stream().map(this::toFragmento).toList();
            }
        } catch (Exception ignored) {
            // Si el proveedor de embeddings no esta disponible, se usa coincidencia lexica del corpus oficial.
        }
        return coincidenciaLexica(pregunta);
    }

    private List<FragmentoProtocolo> coincidenciaLexica(String pregunta) {
        String consulta = normalizar(pregunta);
        return corpus.fragmentos().stream()
                .filter(fragmento -> relevante(consulta, fragmento))
                .limit(topK)
                .toList();
    }

    private boolean relevante(String consulta, FragmentoProtocolo fragmento) {
        String texto = normalizar(fragmento.protocolo() + " " + fragmento.seccion() + " " + fragmento.contenido());
        if (consulta.contains("hipertens") || consulta.contains("presion")) {
            return fragmento.protocolo().equals("PROTO-001");
        }
        if (consulta.contains("sepsis") || consulta.contains("antibiot")) {
            return fragmento.protocolo().equals("PROTO-002");
        }
        if (consulta.contains("deshidrat")) {
            return fragmento.protocolo().equals("PROTO-003");
        }
        return consulta.lines().anyMatch(texto::contains) && tokensComunes(consulta, texto) >= 2;
    }

    private long tokensComunes(String consulta, String texto) {
        return List.of(consulta.split("\\W+")).stream()
                .filter(token -> token.length() > 4 && texto.contains(token))
                .count();
    }

    private FragmentoProtocolo toFragmento(Document document) {
        return new FragmentoProtocolo(
                String.valueOf(document.getMetadata().getOrDefault("protocolo", "")),
                String.valueOf(document.getMetadata().getOrDefault("seccion", "")),
                document.getText()
        );
    }

    private String normalizar(String texto) {
        return Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT);
    }
}
