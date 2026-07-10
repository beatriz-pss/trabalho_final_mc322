package com.unicamp.mc322.ludoteca.model.item;

// Tabletop RPG: a rules system, one or more guide books and (optionally) a dice set.
public final class RPGDeMesa extends Jogo {

    private final String sistema;
    private final boolean precisaDeDados;
    private final int numLivros;

    public RPGDeMesa(String codigo, String titulo, FaixaEtaria faixaEtaria,
                     String sistema, boolean precisaDeDados, int numLivros) {
        super(codigo, titulo, faixaEtaria);
        if (sistema == null || sistema.isBlank()) {
            throw new IllegalArgumentException("sistema must not be blank");
        }
        if (numLivros < 1) {
            throw new IllegalArgumentException("numLivros must be >= 1");
        }
        this.sistema = sistema;
        this.precisaDeDados = precisaDeDados;
        this.numLivros = numLivros;
    }

    public String getSistema() {
        return sistema;
    }

    public boolean precisaDeDados() {
        return precisaDeDados;
    }

    public int getNumLivros() {
        return numLivros;
    }

    @Override
    public TipoJogo tipo() {
        return TipoJogo.RPG;
    }

    @Override
    public int totalDeComponentes() {
        // Guide books count as components; the dice set (when required) counts as one more.
        return numLivros + (precisaDeDados ? 1 : 0);
    }

    @Override
    public String fichaCatalografica() {
        return getTitulo() + " [" + tipo().getDescricao() + "] - sistema " + sistema + ", "
                + numLivros + " livro(s)" + (precisaDeDados ? " + dados" : "")
                + ", faixa " + faixaEtaria().idadeMinima() + "+";
    }
}
