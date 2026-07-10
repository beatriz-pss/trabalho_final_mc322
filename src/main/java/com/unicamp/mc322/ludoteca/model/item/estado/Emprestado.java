package com.unicamp.mc322.ludoteca.model.item.estado;

import com.unicamp.mc322.ludoteca.model.exception.EstadoInvalidoException;

// State: the copy is currently lent to a member.
public final class Emprestado implements EstadoDeCirculacao {

    @Override
    public String nome() {
        return "Emprestado";
    }

    @Override
    public boolean estaDisponivel() {
        return false;
    }

    @Override
    public EstadoDeCirculacao emprestar() {
        throw new EstadoInvalidoException("cannot lend a game that is already on loan");
    }

    @Override
    public EstadoDeCirculacao devolver(boolean completo) {
        // Complete -> back to the shelf; incomplete -> maintenance (Jogo raises JogoIncompletoException).
        return completo ? new Disponivel() : new EmManutencao();
    }

    @Override
    public EstadoDeCirculacao repararConcluido() {
        throw new EstadoInvalidoException("cannot finish repair on a game that is on loan");
    }
}
