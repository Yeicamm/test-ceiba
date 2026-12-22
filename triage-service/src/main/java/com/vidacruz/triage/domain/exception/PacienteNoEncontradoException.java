package com.vidacruz.triage.domain.exception;

import java.util.UUID;

public class PacienteNoEncontradoException extends DomainException {
    public PacienteNoEncontradoException(UUID id) {
        super("No existe el paciente " + id);
    }
}
