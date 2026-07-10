package com.unicamp.mc322.ludoteca.model.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// FaixaEtaria is a rich value object: it carries the minimum age and answers the age rule
// that PoliticaDeEmprestimo relies on.
class FaixaEtariaTest {

    @Test
    void idadeMinimaDeCadaFaixa() {
        assertEquals(0, FaixaEtaria.LIVRE.idadeMinima());
        assertEquals(12, FaixaEtaria.DOZE.idadeMinima());
        assertEquals(18, FaixaEtaria.DEZOITO.idadeMinima());
    }

    @Test
    void permiteIdadeIgualOuAcimaDoMinimo() {
        assertTrue(FaixaEtaria.DOZE.permiteIdade(12));
        assertTrue(FaixaEtaria.DOZE.permiteIdade(30));
    }

    @Test
    void bloqueiaIdadeAbaixoDoMinimo() {
        assertFalse(FaixaEtaria.DOZE.permiteIdade(11));
    }

    @Test
    void faixaLivrePermiteQualquerIdade() {
        assertTrue(FaixaEtaria.LIVRE.permiteIdade(0));
        assertTrue(FaixaEtaria.LIVRE.permiteIdade(5));
    }
}
