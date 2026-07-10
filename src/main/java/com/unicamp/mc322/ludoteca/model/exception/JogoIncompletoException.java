package com.unicamp.mc322.ludoteca.model.exception;

// Checked exception: a return came back with missing pieces; the game is sent to maintenance.
// NOTE: owned by Part C (Fail-Fast strategy) - minimal version here to unblock Part A.
public class JogoIncompletoException extends Exception {

    public JogoIncompletoException(String message) {
        super(message);
    }
}
