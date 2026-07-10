package com.unicamp.mc322.ludoteca.model;

import com.unicamp.mc322.ludoteca.model.item.FaixaEtaria;
import com.unicamp.mc322.ludoteca.model.exception.JogoIncompletoException;

// Interface: contract of anything that can be lent (a game); exposes the State transitions.
public interface Emprestavel extends Identificavel {

    String getTitulo();

    // Age rating of the item, checked against the member profile.
    FaixaEtaria faixaEtaria();

    // Total number of components expected back on return (used by the check-in).
    int totalDeComponentes();

    boolean estaDisponivel();

    // Disponivel -> Emprestado.
    void emprestar();

    // Emprestado -> Disponivel (complete) | EmManutencao (incomplete, throws).
    void devolver(int componentesDevolvidos) throws JogoIncompletoException;

    // EmManutencao -> Disponivel.
    void repararConcluido();
}
