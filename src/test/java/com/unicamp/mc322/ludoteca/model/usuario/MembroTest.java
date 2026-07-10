package com.unicamp.mc322.ludoteca.model.usuario;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.unicamp.mc322.ludoteca.model.Emprestavel;
import com.unicamp.mc322.ludoteca.model.exception.EstadoInvalidoException;
import com.unicamp.mc322.ludoteca.model.item.FaixaEtaria;
import com.unicamp.mc322.ludoteca.model.item.JogoCartas;
import com.unicamp.mc322.ludoteca.model.usuario.perfil.PoliticaComum;
import com.unicamp.mc322.ludoteca.model.usuario.perfil.PoliticaDeEmprestimo;
import com.unicamp.mc322.ludoteca.model.usuario.perfil.PoliticaInfantil;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

// Member: rich state machine with Fail-Fast invariants and Observer reaction.
class MembroTest {

    private final Emprestavel jogo = new JogoCartas("C1", "Uno", FaixaEtaria.SEIS, 54, "shedding");

    private Membro adultoComum() {
        return new Membro("M1", "Ana", 30, new PoliticaComum());
    }

    // --- Fail-Fast no construtor ---

    @Test
    void construtorValidaEntrada() {
        PoliticaDeEmprestimo p = new PoliticaComum();
        assertThrows(IllegalArgumentException.class, () -> new Membro(" ", "Ana", 30, p));
        assertThrows(IllegalArgumentException.class, () -> new Membro("M1", " ", 30, p));
        assertThrows(IllegalArgumentException.class, () -> new Membro("M1", "Ana", -1, p));
        assertThrows(IllegalArgumentException.class, () -> new Membro("M1", "Ana", 30, null));
    }

    // --- Limite por perfil ---

    @Test
    void bloqueiaAoAtingirOLimiteDoPerfil() {
        Membro m = adultoComum(); // limite 3
        assertTrue(m.podeEmprestar());
        m.registrarEmprestimo();
        m.registrarEmprestimo();
        m.registrarEmprestimo();
        assertFalse(m.podeEmprestar(), "no limite nao pode mais emprestar");
        assertThrows(EstadoInvalidoException.class, m::registrarEmprestimo);
    }

    @Test
    void devolverSemEmprestimoAtivoEhViolacao() {
        assertThrows(EstadoInvalidoException.class, () -> adultoComum().registrarDevolucao());
    }

    // --- Multa e suspensao ---

    @Test
    void multaPendenteImpedeEmprestimo() {
        Membro m = adultoComum();
        m.aplicarMulta(new BigDecimal("10.00"));
        assertFalse(m.podeEmprestar());
        m.quitarMulta();
        assertTrue(m.podeEmprestar());
    }

    @Test
    void multaNaoPodeSerNulaOuNegativa() {
        Membro m = adultoComum();
        assertThrows(IllegalArgumentException.class, () -> m.aplicarMulta(null));
        assertThrows(IllegalArgumentException.class, () -> m.aplicarMulta(new BigDecimal("-1.00")));
    }

    @Test
    void suspensaoEReativacaoDependemDaMulta() {
        Membro m = adultoComum();
        m.suspender();
        assertFalse(m.podeEmprestar());
        assertDoesNotThrow(m::reativar);
        assertTrue(m.podeEmprestar());

        m.aplicarMulta(new BigDecimal("5.00"));
        m.suspender();
        assertThrows(EstadoInvalidoException.class, m::reativar);
        m.quitarMulta();
        assertDoesNotThrow(m::reativar);
    }

    // --- Faixa etaria: perfil E idade real ---

    @Test
    void faixaEtariaCombinaPerfilEIdade() {
        Membro crianca = new Membro("K1", "Bia", 8, new PoliticaInfantil());
        assertTrue(crianca.permiteFaixaEtaria(FaixaEtaria.SEIS));
        // Bloqueado pelo perfil infantil.
        assertFalse(crianca.permiteFaixaEtaria(FaixaEtaria.DEZOITO));

        Membro jovem = new Membro("J1", "Caio", 8, new PoliticaComum());
        // Perfil comum permite a faixa, mas a idade real (8) nao alcanca DEZOITO.
        assertFalse(jovem.permiteFaixaEtaria(FaixaEtaria.DEZOITO));
        assertTrue(jovem.permiteFaixaEtaria(FaixaEtaria.OITO));
    }

    // --- Delegacao da multa ao perfil ---

    @Test
    void calcularMultaDelegaAoPerfil() {
        // PoliticaComum usa MultaPorDiaFixa (R$ 2,00/dia).
        assertEquals(new BigDecimal("6.00"), adultoComum().calcularMulta(3, jogo));
    }

    // --- Observer ---

    @Test
    void aoLiberarJogoRegistraAvisoQueEhDrenado() {
        Membro m = adultoComum();
        m.aoLiberarJogo(jogo);
        List<String> avisos = m.coletarAvisos();
        assertEquals(1, avisos.size());
        assertTrue(avisos.get(0).contains("Uno"));
        // Segunda coleta ja vem vazia (read-and-clear).
        assertTrue(m.coletarAvisos().isEmpty());
    }

    // --- Identidade por codigo ---

    @Test
    void igualdadePorCodigo() {
        assertEquals(adultoComum(), new Membro("M1", "Outro Nome", 40, new PoliticaInfantil()));
        assertNotEquals(adultoComum(), new Membro("M2", "Ana", 30, new PoliticaComum()));
    }
}
