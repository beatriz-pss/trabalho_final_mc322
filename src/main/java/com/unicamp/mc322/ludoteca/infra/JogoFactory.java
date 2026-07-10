package com.unicamp.mc322.ludoteca.infra;

import com.unicamp.mc322.ludoteca.model.item.FaixaEtaria;
import com.unicamp.mc322.ludoteca.model.item.Jogo;
import com.unicamp.mc322.ludoteca.model.item.JogoCartas;
import com.unicamp.mc322.ludoteca.model.item.JogoTabuleiro;
import com.unicamp.mc322.ludoteca.model.item.QuebraCabeca;
import com.unicamp.mc322.ludoteca.model.item.RPGDeMesa;
import com.unicamp.mc322.ludoteca.model.item.TipoJogo;

// FACTORY [owned by Part A, lives in infra/]: the single place that decides the concrete
// Jogo subtype from its TipoJogo, used when reconstructing games read from disk.
// No other code should do `new JogoTabuleiro(...)` during deserialization.
public final class JogoFactory {

    private JogoFactory() {
        // Utility class: no instances.
    }

    // Flat data carrier consumed by the factory. It mirrors the fields of the future
    // infra/dto/JogoDTO (Part D). Fields not used by a given type stay at default (0/false/null).
    // DTO HOOK: when Part D delivers JogoDTO, either make it map to this record or replace
    // this parameter type with JogoDTO - the switch below stays exactly the same.
    public record DadosJogo(
            TipoJogo tipo,
            String codigo,
            String titulo,
            FaixaEtaria faixaEtaria,
            // Tabuleiro
            int minJogadores,
            int maxJogadores,
            int duracaoMinutos,
            int numComponentes,
            // Cartas
            int numCartas,
            String mecanica,
            // RPG
            String sistema,
            boolean precisaDeDados,
            int numLivros,
            // Quebra-cabeca
            int numPecas,
            String dificuldade) {
    }

    // The ONE allowed switch(tipo): it concentrates the genesis of every subtype in a single
    // point. Being a switch over the enum, the compiler enforces that all types are handled.
    public static Jogo criar(DadosJogo d) {
        if (d == null || d.tipo() == null) {
            throw new IllegalArgumentException("dados and tipo must not be null");
        }
        return switch (d.tipo()) {
            case TABULEIRO -> new JogoTabuleiro(d.codigo(), d.titulo(), d.faixaEtaria(),
                    d.minJogadores(), d.maxJogadores(), d.duracaoMinutos(), d.numComponentes());
            case CARTAS -> new JogoCartas(d.codigo(), d.titulo(), d.faixaEtaria(),
                    d.numCartas(), d.mecanica());
            case RPG -> new RPGDeMesa(d.codigo(), d.titulo(), d.faixaEtaria(),
                    d.sistema(), d.precisaDeDados(), d.numLivros());
            case QUEBRA_CABECA -> new QuebraCabeca(d.codigo(), d.titulo(), d.faixaEtaria(),
                    d.numPecas(), d.dificuldade());
        };
    }
}
