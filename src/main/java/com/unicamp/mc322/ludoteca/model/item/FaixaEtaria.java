package com.unicamp.mc322.ludoteca.model.item;

// Enum (rich value object): age rating carrying the minimum age in years.
// Scale tuned to the board-game context (finer granularity in early childhood, where
// developmental gaps are largest). Checked against the member profile by PoliticaDeEmprestimo.
public enum FaixaEtaria {
    LIVRE(0),
    SEIS(6),
    OITO(8),
    DEZ(10),
    DOZE(12),
    QUATORZE(14),
    DEZOITO(18);

    private final int idadeMinima;

    FaixaEtaria(int idadeMinima) {
        this.idadeMinima = idadeMinima;
    }

    public int idadeMinima() {
        return idadeMinima;
    }

    // True when a member of the given age is allowed for this rating.
    public boolean permiteIdade(int idade) {
        return idade >= idadeMinima;
    }
}
