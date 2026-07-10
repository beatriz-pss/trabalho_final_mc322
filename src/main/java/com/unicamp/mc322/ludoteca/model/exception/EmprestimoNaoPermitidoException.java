package com.unicamp.mc322.ludoteca.model.exception;

// Checked exception: a recoverable business rule blocks the loan (suspended member,
// simultaneous-loan limit reached, incompatible age rating, or entity not found).
// The service/CLI catches it and turns it into a friendly message - it is not a bug.
public class EmprestimoNaoPermitidoException extends Exception {

    public EmprestimoNaoPermitidoException(String message) {
        super(message);
    }
}
