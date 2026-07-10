package com.unicamp.mc322.ludoteca.model.reserva;

import com.unicamp.mc322.ludoteca.model.Emprestavel;
import com.unicamp.mc322.ludoteca.model.exception.EstadoInvalidoException;
import java.util.ArrayDeque;
import java.util.Deque;

// Observer SUBJECT + generic waiting line for one unavailable game.
// Reserva<T extends Emprestavel> preserves the concrete type of the reserved item (generics).
public final class Reserva<T extends Emprestavel> {

    private final T jogo;
    private final Deque<ObservadorDeReserva> fila = new ArrayDeque<>();

    public Reserva(T jogo) {
        if (jogo == null) {
            throw new IllegalArgumentException("jogo must not be null");
        }
        this.jogo = jogo;
    }

    // Enqueue an observer (a member). Re-reserving by someone already waiting is a no-op.
    public void adicionar(ObservadorDeReserva observador) {
        if (observador == null) {
            throw new IllegalArgumentException("observador must not be null");
        }
        if (!fila.contains(observador)) {
            fila.addLast(observador);
        }
    }

    public boolean estaVazia() {
        return fila.isEmpty();
    }

    // Notify (and remove) the first in line that the game is back. Calling this on an empty
    // queue is a contract violation: the caller must check estaVazia() first (Section 7.2).
    public void notificarProximo() {
        ObservadorDeReserva proximo = fila.pollFirst();
        if (proximo == null) {
            throw new EstadoInvalidoException("no observer waiting in the reservation queue");
        }
        proximo.aoLiberarJogo(jogo);
    }

    // The reserved item; its concrete type is preserved by the generic parameter.
    public T jogo() {
        return jogo;
    }

    // How many are waiting (read-only, handy for the CLI/tests).
    public int tamanhoDaFila() {
        return fila.size();
    }
}
