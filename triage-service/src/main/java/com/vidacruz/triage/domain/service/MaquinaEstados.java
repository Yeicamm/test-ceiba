package com.vidacruz.triage.domain.service;

import com.vidacruz.triage.domain.exception.TransicionInvalidaException;
import com.vidacruz.triage.domain.model.EstadoPaciente;

import java.util.Map;
import java.util.Set;

public class MaquinaEstados {

    private static final Map<EstadoPaciente, Set<EstadoPaciente>> TRANSICIONES = Map.of(
            EstadoPaciente.REGISTRADO, Set.of(EstadoPaciente.EN_CONSULTA, EstadoPaciente.ALTA),
            EstadoPaciente.EN_CONSULTA, Set.of(EstadoPaciente.ALTA),
            EstadoPaciente.ALTA, Set.of()
    );

    public void validar(EstadoPaciente actual, EstadoPaciente destino) {
        if (destino == null) {
            throw new TransicionInvalidaException("El estado destino es obligatorio");
        }
        if (!TRANSICIONES.getOrDefault(actual, Set.of()).contains(destino)) {
            throw new TransicionInvalidaException(
                    "Transicion invalida de " + actual + " a " + destino
            );
        }
    }
}
