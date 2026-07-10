package com.unicamp.mc322.ludoteca.model.item;

// Jigsaw puzzle: a number of pieces and a difficulty label. Each piece is a component.
public final class QuebraCabeca extends Jogo {

    private final int numPecas;
    private final String dificuldade;

    public QuebraCabeca(String codigo, String titulo, FaixaEtaria faixaEtaria,
                        int numPecas, String dificuldade) {
        super(codigo, titulo, faixaEtaria);
        if (numPecas <= 0) {
            throw new IllegalArgumentException("numPecas must be > 0");
        }
        if (dificuldade == null || dificuldade.isBlank()) {
            throw new IllegalArgumentException("dificuldade must not be blank");
        }
        this.numPecas = numPecas;
        this.dificuldade = dificuldade;
    }

    public String getDificuldade() {
        return dificuldade;
    }

    @Override
    public TipoJogo tipo() {
        return TipoJogo.QUEBRA_CABECA;
    }

    @Override
    public int totalDeComponentes() {
        return numPecas;
    }

    @Override
    public String fichaCatalografica() {
        return getTitulo() + " [" + tipo().getDescricao() + "] - "
                + numPecas + " pecas, dificuldade: " + dificuldade
                + ", faixa " + faixaEtaria().idadeMinima() + "+";
    }
}
