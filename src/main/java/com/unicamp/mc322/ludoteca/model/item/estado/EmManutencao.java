package com.unicamp.mc322.ludoteca.model.item.estado;

import com.unicamp.mc322.ludoteca.model.exception.EstadoInvalidoException;

// State: the copy is out of circulation, incomplete or damaged, awaiting repair.
public final class EmManutencao implements EstadoDeCirculacao {

    @Override
    public String nome() {
        return "EmManutencao";
    }

    @Override
    public boolean estaDisponivel() {
        return false;
    }

    @Override
    public EstadoDeCirculacao emprestar() {
        throw new EstadoInvalidoException("cannot lend a game under maintenance");
    }

    @Override
    public EstadoDeCirculacao devolver(boolean completo) {
        throw new EstadoInvalidoException("cannot return a game under maintenance");
    }

    @Override
    public EstadoDeCirculacao repararConcluido() {
        return new Disponivel();
    }
}
