package com.vidacruz.triage.domain;

import com.vidacruz.triage.domain.model.NivelTriage;
import com.vidacruz.triage.domain.model.SignosVitales;
import com.vidacruz.triage.domain.service.ClasificadorTriage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClasificadorTriageTest {

    private final ClasificadorTriage clasificador = new ClasificadorTriage();

    @ParameterizedTest
    @CsvSource({
            "130,180,110,97,36.8,8,15,Dolor toracico,CRITICO",
            "95,150,95,91,37.0,4,15,Dificultad para respirar,URGENTE",
            "88,130,85,98,38.2,6,15,Fiebre,URGENTE_2",
            "72,120,80,99,36.5,2,15,Herida por cortar,NO_URGENTE",
            "70,115,75,99,36.4,0,15,Renovacion de recetario,NO_URGENTE_2",
            "35,80,50,85,35.9,0,6,Inconsciente,CRITICO"
    })
    void clasificaCasosE1aE6(
            int fc, int sis, int dia, int spo2, double temp, int dolor, int gcs, String queja, NivelTriage esperado
    ) {
        NivelTriage nivel = clasificador.clasificar(
                new SignosVitales(fc, sis, dia, spo2, temp, dolor, gcs),
                queja
        );
        assertEquals(esperado, nivel);
    }

    @Test
    void nivelMasGraveGanaCuandoHayVariasCondiciones() {
        NivelTriage nivel = clasificador.clasificar(
                new SignosVitales(130, 95, 60, 91, 39.0, 9, 15),
                "Dolor toracico"
        );
        assertEquals(NivelTriage.CRITICO, nivel);
    }
}
