package com.unicamp.mc322.ludoteca.model.item;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.unicamp.mc322.ludoteca.model.Emprestavel;
import com.unicamp.mc322.ludoteca.model.exception.JogoIncompletoException;
import java.util.List;
import org.junit.jupiter.api.Test;

// Liskov Substitution: every subtype must stand in for Jogo/Emprestavel without surprises.
// The same operations are driven polymorphically over one of each concrete type.
class LspTest {

    private List<Jogo> umDeCadaTipo() {
        return List.of(
                new JogoTabuleiro("T1", "Board", FaixaEtaria.DEZ, 2, 4, 60, 10),
                new JogoCartas("C1", "Cards", FaixaEtaria.SEIS, 54, "trick-taking"),
                new RPGDeMesa("R1", "RPG", FaixaEtaria.DOZE, "D20", true, 2),
                new QuebraCabeca("Q1", "Puzzle", FaixaEtaria.LIVRE, 500, "medio"));
    }

    @Test
    void todoSubtipoRespeitaOContratoBasico() {
        for (Jogo jogo : umDeCadaTipo()) {
            assertNotNull(jogo.tipo(), "tipo() must not be null");
            assertNotNull(jogo.getCodigo());
            assertNotNull(jogo.getTitulo());
            assertNotNull(jogo.faixaEtaria());
            assertTrue(jogo.totalDeComponentes() > 0, "totalDeComponentes must be > 0");
            assertFalse(jogo.fichaCatalografica().isBlank(), "fichaCatalografica must not be blank");
        }
    }

    @Test
    void todoSubtipoSegueOMesmoCicloDeEmprestimo() {
        for (Jogo jogo : umDeCadaTipo()) {
            // Uses the Emprestavel view to prove substitutability at the interface level.
            Emprestavel item = jogo;
            assertTrue(item.estaDisponivel());
            item.emprestar();
            assertFalse(item.estaDisponivel());
            // A complete return (all components) always brings any subtype back to the shelf.
            assertDoesNotThrow(() -> item.devolver(item.totalDeComponentes()));
            assertTrue(item.estaDisponivel());
        }
    }

    @Test
    void todoSubtipoTrataDevolucaoIncompletaDaMesmaForma() {
        for (Jogo jogo : umDeCadaTipo()) {
            // The incomplete-return branch is the one that mutates state AND throws; it must
            // behave uniformly across every subtype for substitutability to actually hold.
            Emprestavel item = jogo;
            item.emprestar();
            assertThrows(JogoIncompletoException.class,
                    () -> item.devolver(item.totalDeComponentes() - 1),
                    "an incomplete return must signal the business failure");
            assertFalse(item.estaDisponivel(),
                    "an incomplete return must leave the copy out of circulation (maintenance)");
            // Repair then brings any subtype back to the shelf.
            assertDoesNotThrow(item::repararConcluido);
            assertTrue(item.estaDisponivel());
        }
    }

    @Test
    void cadaSubtipoTemUmTipoDistinto() {
        List<Jogo> jogos = umDeCadaTipo();
        assertEquals(TipoJogo.TABULEIRO, jogos.get(0).tipo());
        assertEquals(TipoJogo.CARTAS, jogos.get(1).tipo());
        assertEquals(TipoJogo.RPG, jogos.get(2).tipo());
        assertEquals(TipoJogo.QUEBRA_CABECA, jogos.get(3).tipo());
    }
}
