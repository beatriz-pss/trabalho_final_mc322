package com.unicamp.mc322.ludoteca.infra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.unicamp.mc322.ludoteca.infra.JogoFactory.DadosJogo;
import com.unicamp.mc322.ludoteca.model.item.FaixaEtaria;
import com.unicamp.mc322.ludoteca.model.item.Jogo;
import com.unicamp.mc322.ludoteca.model.item.JogoCartas;
import com.unicamp.mc322.ludoteca.model.item.JogoTabuleiro;
import com.unicamp.mc322.ludoteca.model.item.QuebraCabeca;
import com.unicamp.mc322.ludoteca.model.item.RPGDeMesa;
import com.unicamp.mc322.ludoteca.model.item.TipoJogo;
import org.junit.jupiter.api.Test;

// Factory: given the discriminator tipo, it must rebuild the correct concrete subtype
// (this is the deserialization path). Bad data still fails fast via the subtype constructor.
class JogoFactoryTest {

    @Test
    void criaTabuleiro() {
        DadosJogo d = new DadosJogo(TipoJogo.TABULEIRO, "T1", "Catan", FaixaEtaria.DEZ,
                3, 4, 90, 120, 0, null, null, false, 0, 0, null);
        Jogo jogo = JogoFactory.criar(d);
        assertInstanceOf(JogoTabuleiro.class, jogo);
        assertEquals(TipoJogo.TABULEIRO, jogo.tipo());
        assertEquals(120, jogo.totalDeComponentes());
    }

    @Test
    void criaCartas() {
        DadosJogo d = new DadosJogo(TipoJogo.CARTAS, "C1", "Uno", FaixaEtaria.SEIS,
                0, 0, 0, 0, 108, "shedding", null, false, 0, 0, null);
        Jogo jogo = JogoFactory.criar(d);
        assertInstanceOf(JogoCartas.class, jogo);
        assertEquals(108, jogo.totalDeComponentes());
    }

    @Test
    void criaRpg() {
        DadosJogo d = new DadosJogo(TipoJogo.RPG, "R1", "D&D", FaixaEtaria.DOZE,
                0, 0, 0, 0, 0, null, "D20", true, 3, 0, null);
        Jogo jogo = JogoFactory.criar(d);
        assertInstanceOf(RPGDeMesa.class, jogo);
        // 3 books + 1 dice set.
        assertEquals(4, jogo.totalDeComponentes());
    }

    @Test
    void criaQuebraCabeca() {
        DadosJogo d = new DadosJogo(TipoJogo.QUEBRA_CABECA, "Q1", "Paisagem", FaixaEtaria.LIVRE,
                0, 0, 0, 0, 0, null, null, false, 0, 1000, "dificil");
        Jogo jogo = JogoFactory.criar(d);
        assertInstanceOf(QuebraCabeca.class, jogo);
        assertEquals(1000, jogo.totalDeComponentes());
    }

    @Test
    void dadosNulosSaoRejeitados() {
        assertThrows(IllegalArgumentException.class, () -> JogoFactory.criar(null));
    }

    @Test
    void dadosInvalidosPropagamFalhaDoConstrutor() {
        // numCartas <= 0 must still fail fast through the JogoCartas constructor.
        DadosJogo d = new DadosJogo(TipoJogo.CARTAS, "C1", "Uno", FaixaEtaria.SEIS,
                0, 0, 0, 0, 0, "shedding", null, false, 0, 0, null);
        assertThrows(IllegalArgumentException.class, () -> JogoFactory.criar(d));
    }
}
