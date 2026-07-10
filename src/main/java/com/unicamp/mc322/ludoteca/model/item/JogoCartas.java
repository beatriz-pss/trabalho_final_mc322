package com.unicamp.mc322.ludoteca.model.item;

// Card game: a deck of cards plus a named mechanic. Each card is a component to check on return.
public final class JogoCartas extends Jogo {

    private final int numCartas;
    private final String mecanica;

    public JogoCartas(String codigo, String titulo, FaixaEtaria faixaEtaria,
                      int numCartas, String mecanica) {
        super(codigo, titulo, faixaEtaria);
        if (numCartas <= 0) {
            throw new IllegalArgumentException("numCartas must be > 0");
        }
        if (mecanica == null || mecanica.isBlank()) {
            throw new IllegalArgumentException("mecanica must not be blank");
        }
        this.numCartas = numCartas;
        this.mecanica = mecanica;
    }

    public int getNumCartas() {
        return numCartas;
    }

    public String getMecanica() {
        return mecanica;
    }

    @Override
    public TipoJogo tipo() {
        return TipoJogo.CARTAS;
    }

    @Override
    public int totalDeComponentes() {
        return numCartas;
    }

    @Override
    public String fichaCatalografica() {
        return getTitulo() + " [" + tipo().getDescricao() + "] - "
                + numCartas + " cartas, mecanica: " + mecanica
                + ", faixa " + faixaEtaria().idadeMinima() + "+";
    }
}
