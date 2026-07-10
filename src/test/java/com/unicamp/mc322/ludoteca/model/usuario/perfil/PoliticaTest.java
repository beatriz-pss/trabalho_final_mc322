package com.unicamp.mc322.ludoteca.model.usuario.perfil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.unicamp.mc322.ludoteca.model.item.FaixaEtaria;
import com.unicamp.mc322.ludoteca.model.multa.MultaPorDiaFixa;
import com.unicamp.mc322.ludoteca.model.multa.MultaProgressiva;
import org.junit.jupiter.api.Test;

// Strategy per profile: prazo/limite/faixas and the fine rule each profile owns.
class PoliticaTest {

    @Test
    void comumPermiteTodasAsFaixasEUsaMultaFixa() {
        PoliticaComum p = new PoliticaComum();
        assertEquals(7, p.prazoEmDias());
        assertEquals(3, p.limiteDeEmprestimosSimultaneos());
        assertTrue(p.permiteFaixaEtaria(FaixaEtaria.DEZOITO));
        assertInstanceOf(MultaPorDiaFixa.class, p.calculadoraDeMulta());
    }

    @Test
    void premiumTemPrazoELimiteMaioresEUsaMultaProgressiva() {
        PoliticaPremium p = new PoliticaPremium();
        assertEquals(14, p.prazoEmDias());
        assertEquals(5, p.limiteDeEmprestimosSimultaneos());
        assertTrue(p.permiteFaixaEtaria(FaixaEtaria.DEZOITO));
        assertInstanceOf(MultaProgressiva.class, p.calculadoraDeMulta());
    }

    @Test
    void infantilBloqueiaFaixasAcimaDeDoze() {
        PoliticaInfantil p = new PoliticaInfantil();
        assertEquals(2, p.limiteDeEmprestimosSimultaneos());
        assertTrue(p.permiteFaixaEtaria(FaixaEtaria.LIVRE));
        assertTrue(p.permiteFaixaEtaria(FaixaEtaria.DOZE));
        assertFalse(p.permiteFaixaEtaria(FaixaEtaria.QUATORZE));
        assertFalse(p.permiteFaixaEtaria(FaixaEtaria.DEZOITO));
    }
}
