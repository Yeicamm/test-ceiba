package com.vidacruz.triage.domain;

import com.vidacruz.triage.domain.exception.TransicionInvalidaException;
import com.vidacruz.triage.domain.model.EstadoPaciente;
import com.vidacruz.triage.domain.service.MaquinaEstados;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MaquinaEstadosTest {

    private final MaquinaEstados maquina = new MaquinaEstados();

    @Test
    void permiteTransicionesValidas() {
        assertDoesNotThrow(() -> maquina.validar(EstadoPaciente.REGISTRADO, EstadoPaciente.EN_CONSULTA));
        assertDoesNotThrow(() -> maquina.validar(EstadoPaciente.REGISTRADO, EstadoPaciente.ALTA));
        assertDoesNotThrow(() -> maquina.validar(EstadoPaciente.EN_CONSULTA, EstadoPaciente.ALTA));
    }

    @Test
    void rechazaTransicionesInvalidas() {
        assertThrows(TransicionInvalidaException.class,
                () -> maquina.validar(EstadoPaciente.ALTA, EstadoPaciente.EN_CONSULTA));
        assertThrows(TransicionInvalidaException.class,
                () -> maquina.validar(EstadoPaciente.EN_CONSULTA, EstadoPaciente.REGISTRADO));
    }
}
