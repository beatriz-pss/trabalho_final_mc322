package com.unicamp.mc322.ludoteca.model.multa;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.unicamp.mc322.ludoteca.model.Emprestavel;
import com.unicamp.mc322.ludoteca.model.item.FaixaEtaria;
import com.unicamp.mc322.ludoteca.model.item.JogoCartas;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

// Fine strategies: the business rule is the value per day, not a getter.
class MultaTest {

    private final Emprestavel jogo = new JogoCartas("C1", "Uno", FaixaEtaria.SEIS, 54, "shedding");

    // --- MultaPorDiaFixa: R$ 2,00/dia ---

    @Test
    void fixaEmDiaNaoCobra() {
        assertEquals(BigDecimal.ZERO, new MultaPorDiaFixa().calcular(0, jogo));
    }

    @Test
    void fixaCobraDoisPorDia() {
        assertEquals(new BigDecimal("10.00"), new MultaPorDiaFixa().calcular(5, jogo));
    }

    // --- MultaProgressiva: R$ 1,00/dia ate o 3o, R$ 3,00/dia do 4o em diante ---

    @Test
    void progressivaEmDiaNaoCobra() {
        assertEquals(BigDecimal.ZERO, new MultaProgressiva().calcular(0, jogo));
    }

    @Test
    void progressivaSoNaFaixaInicial() {
        // 3 dias * 1,00.
        assertEquals(new BigDecimal("3.00"), new MultaProgressiva().calcular(3, jogo));
    }

    @Test
    void progressivaAgravaAposTerceiroDia() {
        // 3 dias * 1,00 + 2 dias * 3,00 = 9,00.
        assertEquals(new BigDecimal("9.00"), new MultaProgressiva().calcular(5, jogo));
    }
}
