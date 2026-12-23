package com.vidacruz.asistente.domain.service;

import com.vidacruz.asistente.domain.model.ConsultaClinica;
import com.vidacruz.asistente.domain.model.FragmentoProtocolo;
import com.vidacruz.asistente.domain.model.FuenteProtocolo;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ValidadorRespuestaClinica {

    public ConsultaClinica validar(ConsultaClinica respuesta, List<FragmentoProtocolo> contexto) {
        if (contexto == null || contexto.isEmpty()) {
            return ConsultaClinica.sinProtocolo();
        }
        if (respuesta == null || respuesta.fuentes() == null || respuesta.fuentes().isEmpty()) {
            return respuestaExtractiva(contexto);
        }
        Set<String> permitidas = contexto.stream()
                .map(fragmento -> fragmento.protocolo() + "|" + fragmento.seccion())
                .collect(Collectors.toSet());
        boolean fuentesValidas = respuesta.fuentes().stream()
                .allMatch(fuente -> permitidas.contains(fuente.protocolo() + "|" + fuente.seccion())
                        || contexto.stream().anyMatch(fragmento -> fragmento.protocolo().equals(fuente.protocolo())));
        if (!fuentesValidas) {
            return respuestaExtractiva(contexto);
        }
        return respuesta;
    }

    private ConsultaClinica respuestaExtractiva(List<FragmentoProtocolo> contexto) {
        FragmentoProtocolo primero = contexto.getFirst();
        return new ConsultaClinica(
                primero.contenido(),
                List.of(new FuenteProtocolo(primero.protocolo(), primero.seccion()))
        );
    }
}
