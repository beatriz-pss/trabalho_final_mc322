package com.unicamp.mc322.ludoteca.model.item;

// Enum: discriminator of the game types, used by the Factory and the CLI.
// It only labels the type; it must never drive behaviour through a switch.
public enum TipoJogo {
    TABULEIRO("Jogo de Tabuleiro"),
    CARTAS("Jogo de Cartas"),
    RPG("RPG de Mesa"),
    QUEBRA_CABECA("Quebra-Cabeca");

    private final String descricao;

    TipoJogo(String descricao) {
        this.descricao = descricao;
    }

    // Human-readable label for the CLI.
    public String getDescricao() {
        return descricao;
    }
}
