package com.unicamp.mc322.ludoteca.model.item.estado;

// State interface: circulation state of a copy (Disponivel/Emprestado/EmManutencao).
// Each transition returns the next state; illegal transitions throw EstadoInvalidoException.
// Sealed: the set of states is closed, so the compiler guarantees no fourth state can appear.
public sealed interface EstadoDeCirculacao permits Disponivel, Emprestado, EmManutencao {

    String nome();

    boolean estaDisponivel();

    // Disponivel -> Emprestado (illegal elsewhere).
    EstadoDeCirculacao emprestar();

    // Emprestado -> Disponivel (complete) | EmManutencao (incomplete) (illegal elsewhere).
    EstadoDeCirculacao devolver(boolean completo);

    // EmManutencao -> Disponivel (illegal elsewhere).
    EstadoDeCirculacao repararConcluido();
}
