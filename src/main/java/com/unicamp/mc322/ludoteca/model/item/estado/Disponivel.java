package com.unicamp.mc322.ludoteca.model.item.estado;

import com.unicamp.mc322.ludoteca.model.exception.EstadoInvalidoException;

// State: the copy is on the shelf, ready to be lent.
public final class Disponivel implements EstadoDeCirculacao {

    @Override
    public String nome() {
        return "Disponivel";
    }

    @Override
    public boolean estaDisponivel() {
        return true;
    }

    @Override
    public EstadoDeCirculacao emprestar() {
        return new Emprestado();
    }

    @Override
    public EstadoDeCirculacao devolver(boolean completo) {
        throw new EstadoInvalidoException("cannot return a game that is not on loan");
    }

    @Override
    public EstadoDeCirculacao repararConcluido() {
        throw new EstadoInvalidoException("cannot finish repair on a game that is not under maintenance");
    }
}
