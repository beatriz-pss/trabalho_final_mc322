package com.unicamp.mc322.ludoteca.model.item;

import com.unicamp.mc322.ludoteca.model.Emprestavel;
import com.unicamp.mc322.ludoteca.model.exception.JogoIncompletoException;
import com.unicamp.mc322.ludoteca.model.item.estado.Disponivel;
import com.unicamp.mc322.ludoteca.model.item.estado.EstadoDeCirculacao;

// Abstract base of the catalog. It is the CONTEXT of the State pattern: it holds the
// current circulation state and delegates every transition to it (late binding).
// Common data lives here; what varies per game type is deferred to the subtypes (LSP).
// Sealed: the catalog is a closed set of four game types (compiler-enforced exhaustiveness).
public abstract sealed class Jogo implements Emprestavel
        permits JogoTabuleiro, JogoCartas, RPGDeMesa, QuebraCabeca {

    private final String codigo;
    private final String titulo;
    private final FaixaEtaria faixaEtaria;
    private EstadoDeCirculacao estado;

    // Fail-Fast: an invalid game never comes to exist. This base validates the shared fields;
    // the "totalDeComponentes() > 0" invariant is each subtype's responsibility (it cannot be
    // checked here - the abstract method would run before the subclass fields are initialized).
    protected Jogo(String codigo, String titulo, FaixaEtaria faixaEtaria) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("codigo must not be blank");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("titulo must not be blank");
        }
        if (faixaEtaria == null) {
            throw new IllegalArgumentException("faixaEtaria must not be null");
        }
        this.codigo = codigo;
        this.titulo = titulo;
        this.faixaEtaria = faixaEtaria;
        this.estado = new Disponivel();
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    @Override
    public String getTitulo() {
        return titulo;
    }

    @Override
    public FaixaEtaria faixaEtaria() {
        return faixaEtaria;
    }

    @Override
    public boolean estaDisponivel() {
        return estado.estaDisponivel();
    }

    // Name of the current state ("Disponivel"/"Emprestado"/"EmManutencao"); handy for the CLI and tests.
    public String estadoAtual() {
        return estado.nome();
    }

    @Override
    public void emprestar() {
        this.estado = estado.emprestar();
    }

    @Override
    public void devolver(int componentesDevolvidos) throws JogoIncompletoException {
        boolean completo = componentesDevolvidos >= totalDeComponentes();
        // Transition first: an incomplete return already moves the copy to maintenance...
        this.estado = estado.devolver(completo);
        // ...then signal the business failure so the service can react.
        if (!completo) {
            throw new JogoIncompletoException(
                    "game '" + codigo + "' returned incomplete: "
                            + componentesDevolvidos + "/" + totalDeComponentes() + " components");
        }
    }

    @Override
    public void repararConcluido() {
        this.estado = estado.repararConcluido();
    }

    // What each concrete game type must define.
    public abstract TipoJogo tipo();

    @Override
    public abstract int totalDeComponentes();

    // One-line catalog card describing the game.
    public abstract String fichaCatalografica();
}
