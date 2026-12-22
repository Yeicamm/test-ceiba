package com.vidacruz.triage.domain.service;

import com.vidacruz.triage.domain.model.NivelTriage;
import com.vidacruz.triage.domain.model.SignosVitales;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;

public class ClasificadorTriage {

    private static final Set<String> QUEJAS_ADMINISTRATIVAS = Set.of(
            "documentos",
            "recoleccion de resultados",
            "renovacion de recetario",
            "vacunacion",
            "seguimiento"
    );

    public NivelTriage clasificar(SignosVitales signos, String quejaPrincipal) {
        if (esCritico(signos)) {
            return NivelTriage.CRITICO;
        }
        if (esUrgente(signos)) {
            return NivelTriage.URGENTE;
        }
        if (esUrgente2(signos)) {
            return NivelTriage.URGENTE_2;
        }
        if (esQuejaAdministrativa(quejaPrincipal)) {
            return NivelTriage.NO_URGENTE_2;
        }
        return NivelTriage.NO_URGENTE;
    }

    private boolean esCritico(SignosVitales s) {
        return s.frecuenciaCardiaca() < 40
                || s.frecuenciaCardiaca() > 120
                || s.spo2() < 90
                || s.presionSistolica() < 90
                || s.gcs() <= 8;
    }

    private boolean esUrgente(SignosVitales s) {
        return (s.spo2() >= 90 && s.spo2() <= 93)
                || (s.presionSistolica() >= 90 && s.presionSistolica() <= 100)
                || s.temperatura() >= 38.5
                || (s.gcs() >= 9 && s.gcs() <= 13);
    }

    private boolean esUrgente2(SignosVitales s) {
        return (s.frecuenciaCardiaca() >= 90 && s.frecuenciaCardiaca() <= 120)
                || (s.temperatura() >= 38.0 && s.temperatura() < 38.5)
                || s.dolor() >= 7;
    }

    private boolean esQuejaAdministrativa(String quejaPrincipal) {
        String normalizada = normalizar(quejaPrincipal);
        return QUEJAS_ADMINISTRATIVAS.stream().anyMatch(normalizada::contains);
    }

    static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return sinAcentos.toLowerCase(Locale.ROOT).trim();
    }
}
