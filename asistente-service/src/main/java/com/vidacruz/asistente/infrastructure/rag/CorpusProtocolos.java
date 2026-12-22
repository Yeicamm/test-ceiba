package com.vidacruz.asistente.infrastructure.rag;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vidacruz.asistente.domain.model.FragmentoProtocolo;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
public class CorpusProtocolos {

    private final List<FragmentoProtocolo> fragmentos;

    public CorpusProtocolos(ObjectMapper objectMapper) throws IOException {
        this.fragmentos = objectMapper.readValue(
                new ClassPathResource("protocolos.json").getInputStream(),
                new TypeReference<>() {
                }
        );
    }

    public List<FragmentoProtocolo> fragmentos() {
        return fragmentos;
    }
}
