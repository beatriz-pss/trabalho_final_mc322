package com.unicamp.mc322.ludoteca.model.item;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.unicamp.mc322.ludoteca.model.exception.EstadoInvalidoException;
import com.unicamp.mc322.ludoteca.model.exception.JogoIncompletoException;
import org.junit.jupiter.api.Test;

// Jogo is the State context: it delegates every transition to its current state (late binding).
// This exercises the full lifecycle through the Jogo API rather than the state objects directly.
class JogoCicloDeVidaTest {

    // A board game with 10 components, used as the concrete context.
    private Jogo novoJogo() {
        return new JogoTabuleiro("T1", "Test Board", FaixaEtaria.DEZ, 2, 4, 60, 10);
    }

    @Test
    void comecaDisponivel() {
        Jogo jogo = novoJogo();
        assertTrue(jogo.estaDisponivel());
        assertEquals("Disponivel", jogo.estadoAtual());
    }

    @Test
    void emprestarTornaIndisponivel() {
        Jogo jogo = novoJogo();
        jogo.emprestar();
        assertFalse(jogo.estaDisponivel());
        assertEquals("Emprestado", jogo.estadoAtual());
    }

    @Test
    void devolucaoCompletaVoltaParaPrateleira() {
        Jogo jogo = novoJogo();
        jogo.emprestar();
        assertDoesNotThrow(() -> jogo.devolver(10));
        assertTrue(jogo.estaDisponivel());
        assertEquals("Disponivel", jogo.estadoAtual());
    }

    @Test
    void devolucaoIncompletaVaiParaManutencaoELancaExcecao() {
        Jogo jogo = novoJogo();
        jogo.emprestar();
        // Fewer components than expected: the copy already moved to maintenance...
        assertThrows(JogoIncompletoException.class, () -> jogo.devolver(9));
        // ...and it must NOT be back on the shelf.
        assertEquals("EmManutencao", jogo.estadoAtual());
        assertFalse(jogo.estaDisponivel());
    }

    @Test
    void reparoConcluidoVoltaParaPrateleira() throws Exception {
        Jogo jogo = novoJogo();
        jogo.emprestar();
        try {
            jogo.devolver(9); // sends it to maintenance
        } catch (JogoIncompletoException expected) {
            // expected on an incomplete return
        }
        jogo.repararConcluido();
        assertTrue(jogo.estaDisponivel());
        assertEquals("Disponivel", jogo.estadoAtual());
    }

    @Test
    void emprestarDuasVezesEhIlegal() {
        Jogo jogo = novoJogo();
        jogo.emprestar();
        assertThrows(EstadoInvalidoException.class, jogo::emprestar);
    }

    @Test
    void devolverSemEmprestarEhIlegal() {
        Jogo jogo = novoJogo();
        assertThrows(EstadoInvalidoException.class, () -> jogo.devolver(10));
    }
}
