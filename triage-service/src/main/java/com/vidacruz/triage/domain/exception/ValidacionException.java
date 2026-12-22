package com.vidacruz.triage.domain.exception;

public class ValidacionException extends DomainException {
    private final String campo;

    public ValidacionException(String campo, String message) {
        super(message);
        this.campo = campo;
    }

    public String campo() {
        return campo;
    }
}
