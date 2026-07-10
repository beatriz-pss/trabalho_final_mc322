package com.unicamp.mc322.ludoteca.model.exception;

// Unchecked exception: contract violation (illegal state transition) - it is a bug, fail fast.
// NOTE: owned by Part C (Fail-Fast strategy) - minimal version here to unblock Part A.
public class EstadoInvalidoException extends RuntimeException {

    public EstadoInvalidoException(String message) {
        super(message);
    }
}
