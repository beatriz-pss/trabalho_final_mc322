package com.unicamp.mc322.ludoteca.model.item;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

// Fail-Fast (Section 11): an invalid game must never come to exist.
// Bad arguments are rejected in the constructor with IllegalArgumentException.
class JogoValidacaoTest {

    // --- Base validations (checked through a concrete subtype) ---

    @Test
    void codigoVazioEhRejeitado() {
        assertThrows(IllegalArgumentException.class,
                () -> new JogoTabuleiro(" ", "Board", FaixaEtaria.LIVRE, 1, 4, 30, 5));
    }

    @Test
    void tituloVazioEhRejeitado() {
        assertThrows(IllegalArgumentException.class,
                () -> new JogoTabuleiro("T1", "", FaixaEtaria.LIVRE, 1, 4, 30, 5));
    }

    @Test
    void faixaEtariaNulaEhRejeitada() {
        assertThrows(IllegalArgumentException.class,
                () -> new JogoTabuleiro("T1", "Board", null, 1, 4, 30, 5));
    }

    // --- JogoTabuleiro ---

    @Test
    void tabuleiroValido() {
        Jogo jogo = assertDoesNotThrow(
                () -> new JogoTabuleiro("T1", "Catan", FaixaEtaria.DEZ, 3, 4, 90, 120));
        assertEquals(TipoJogo.TABULEIRO, jogo.tipo());
        assertEquals(120, jogo.totalDeComponentes());
    }

    @Test
    void tabuleiroMinMenorQueUmEhRejeitado() {
        assertThrows(IllegalArgumentException.class,
                () -> new JogoTabuleiro("T1", "Board", FaixaEtaria.LIVRE, 0, 4, 30, 5));
    }

    @Test
    void tabuleiroMaxMenorQueMinEhRejeitado() {
        assertThrows(IllegalArgumentException.class,
                () -> new JogoTabuleiro("T1", "Board", FaixaEtaria.LIVRE, 4, 2, 30, 5));
    }

    @Test
    void tabuleiroDuracaoNaoPositivaEhRejeitada() {
        assertThrows(IllegalArgumentException.class,
                () -> new JogoTabuleiro("T1", "Board", FaixaEtaria.LIVRE, 1, 4, 0, 5));
    }

    @Test
    void tabuleiroComponentesNaoPositivosEhRejeitado() {
        assertThrows(IllegalArgumentException.class,
                () -> new JogoTabuleiro("T1", "Board", FaixaEtaria.LIVRE, 1, 4, 30, 0));
    }

    // --- JogoCartas ---

    @Test
    void cartasValido() {
        Jogo jogo = assertDoesNotThrow(
                () -> new JogoCartas("C1", "Uno", FaixaEtaria.SEIS, 108, "shedding"));
        assertEquals(TipoJogo.CARTAS, jogo.tipo());
        assertEquals(108, jogo.totalDeComponentes());
    }

    @Test
    void cartasNumeroNaoPositivoEhRejeitado() {
        assertThrows(IllegalArgumentException.class,
                () -> new JogoCartas("C1", "Uno", FaixaEtaria.SEIS, 0, "shedding"));
    }

    @Test
    void cartasMecanicaVaziaEhRejeitada() {
        assertThrows(IllegalArgumentException.class,
                () -> new JogoCartas("C1", "Uno", FaixaEtaria.SEIS, 108, "  "));
    }

    // --- RPGDeMesa ---

    @Test
    void rpgValidoContaDadosComoComponente() {
        RPGDeMesa jogo = assertDoesNotThrow(
                () -> new RPGDeMesa("R1", "D&D", FaixaEtaria.DOZE, "D20", true, 3));
        assertEquals(TipoJogo.RPG, jogo.tipo());
        // 3 books + 1 dice set.
        assertEquals(4, jogo.totalDeComponentes());
    }

    @Test
    void rpgSemDadosNaoContaDadoExtra() {
        RPGDeMesa jogo = new RPGDeMesa("R2", "Fate", FaixaEtaria.DOZE, "Fate", false, 2);
        assertEquals(2, jogo.totalDeComponentes());
    }

    @Test
    void rpgSistemaVazioEhRejeitado() {
        assertThrows(IllegalArgumentException.class,
                () -> new RPGDeMesa("R1", "D&D", FaixaEtaria.DOZE, " ", true, 3));
    }

    @Test
    void rpgSemLivrosEhRejeitado() {
        assertThrows(IllegalArgumentException.class,
                () -> new RPGDeMesa("R1", "D&D", FaixaEtaria.DOZE, "D20", true, 0));
    }

    // --- QuebraCabeca ---

    @Test
    void quebraCabecaValido() {
        Jogo jogo = assertDoesNotThrow(
                () -> new QuebraCabeca("Q1", "Paisagem", FaixaEtaria.LIVRE, 1000, "dificil"));
        assertEquals(TipoJogo.QUEBRA_CABECA, jogo.tipo());
        assertEquals(1000, jogo.totalDeComponentes());
    }

    @Test
    void quebraCabecaPecasNaoPositivasEhRejeitado() {
        assertThrows(IllegalArgumentException.class,
                () -> new QuebraCabeca("Q1", "Paisagem", FaixaEtaria.LIVRE, 0, "dificil"));
    }

    @Test
    void quebraCabecaDificuldadeVaziaEhRejeitada() {
        assertThrows(IllegalArgumentException.class,
                () -> new QuebraCabeca("Q1", "Paisagem", FaixaEtaria.LIVRE, 1000, ""));
    }
}
