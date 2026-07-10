package com.unicamp.mc322.ludoteca.model.item;

// Board game: players range, play time and a fixed number of physical components.
public final class JogoTabuleiro extends Jogo {

    private final int minJogadores;
    private final int maxJogadores;
    private final int duracaoMinutos;
    private final int numComponentes;

    public JogoTabuleiro(String codigo, String titulo, FaixaEtaria faixaEtaria,
                         int minJogadores, int maxJogadores, int duracaoMinutos, int numComponentes) {
        super(codigo, titulo, faixaEtaria);
        if (minJogadores < 1) {
            throw new IllegalArgumentException("minJogadores must be >= 1");
        }
        if (maxJogadores < minJogadores) {
            throw new IllegalArgumentException("maxJogadores must be >= minJogadores");
        }
        if (duracaoMinutos <= 0) {
            throw new IllegalArgumentException("duracaoMinutos must be > 0");
        }
        if (numComponentes <= 0) {
            throw new IllegalArgumentException("numComponentes must be > 0");
        }
        this.minJogadores = minJogadores;
        this.maxJogadores = maxJogadores;
        this.duracaoMinutos = duracaoMinutos;
        this.numComponentes = numComponentes;
    }

    public int getMinJogadores() {
        return minJogadores;
    }

    public int getMaxJogadores() {
        return maxJogadores;
    }

    public int getDuracaoMinutos() {
        return duracaoMinutos;
    }

    @Override
    public TipoJogo tipo() {
        return TipoJogo.TABULEIRO;
    }

    @Override
    public int totalDeComponentes() {
        return numComponentes;
    }

    @Override
    public String fichaCatalografica() {
        return getTitulo() + " [" + tipo().getDescricao() + "] - "
                + minJogadores + "-" + maxJogadores + " jogadores, "
                + duracaoMinutos + " min, faixa " + faixaEtaria().idadeMinima() + "+, "
                + numComponentes + " componentes";
    }
}
