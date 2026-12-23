package com.vidacruz.triage.domain;

import com.vidacruz.triage.domain.exception.ValidacionException;
import com.vidacruz.triage.domain.model.SignosVitales;
import com.vidacruz.triage.domain.service.ValidadorPaciente;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidadorPacienteTest {

    private final ValidadorPaciente validador = new ValidadorPaciente();

    @Test
    void rechazaPresionDiastolicaMayorOIgualQueSistolica() {
        ValidacionException ex = assertThrows(ValidacionException.class, () ->
                validador.validar("Ana Perez", 30, new SignosVitales(80, 120, 120, 98, 36.5, 1, 15), "Control"));
        assertEquals("presionDiastolica", ex.campo());
    }

    @Test
    void rechazaFrecuenciaFueraDeRango() {
        ValidacionException ex = assertThrows(ValidacionException.class, () ->
                validador.validar("Ana Perez", 30, new SignosVitales(10, 120, 80, 98, 36.5, 1, 15), "Control"));
        assertEquals("frecuenciaCardiaca", ex.campo());
    }
}
