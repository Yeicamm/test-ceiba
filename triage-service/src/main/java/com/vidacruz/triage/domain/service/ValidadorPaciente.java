package com.vidacruz.triage.domain.service;

import com.vidacruz.triage.domain.exception.ValidacionException;
import com.vidacruz.triage.domain.model.SignosVitales;

public class ValidadorPaciente {

    public void validar(String nombreCompleto, Integer edad, SignosVitales signos, String quejaPrincipal) {
        if (nombreCompleto == null || nombreCompleto.trim().length() < 3 || nombreCompleto.trim().length() > 100) {
            throw new ValidacionException("nombreCompleto", "nombreCompleto debe tener entre 3 y 100 caracteres");
        }
        rango("edad", edad, 0, 120);
        if (signos == null) {
            throw new ValidacionException("signosVitales", "Los signos vitales son obligatorios");
        }
        rango("frecuenciaCardiaca", signos.frecuenciaCardiaca(), 20, 250);
        rango("presionSistolica", signos.presionSistolica(), 60, 260);
        rango("presionDiastolica", signos.presionDiastolica(), 30, 160);
        if (signos.presionDiastolica() >= signos.presionSistolica()) {
            throw new ValidacionException("presionDiastolica", "presionDiastolica debe ser menor que presionSistolica");
        }
        rango("spo2", signos.spo2(), 70, 100);
        if (signos.temperatura() < 34.0 || signos.temperatura() > 42.0) {
            throw new ValidacionException("temperatura", "temperatura debe estar entre 34.0 y 42.0");
        }
        rango("dolor", signos.dolor(), 0, 10);
        rango("gcs", signos.gcs(), 3, 15);
        if (quejaPrincipal == null || quejaPrincipal.isBlank()) {
            throw new ValidacionException("quejaPrincipal", "quejaPrincipal es obligatoria");
        }
    }

    private void rango(String campo, Integer valor, int min, int max) {
        if (valor == null || valor < min || valor > max) {
            throw new ValidacionException(campo, campo + " debe estar entre " + min + " y " + max);
        }
    }
}
