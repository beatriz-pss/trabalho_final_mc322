package com.unicamp.mc322.ludoteca.model.reserva;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.unicamp.mc322.ludoteca.model.exception.EstadoInvalidoException;
import com.unicamp.mc322.ludoteca.model.item.FaixaEtaria;
import com.unicamp.mc322.ludoteca.model.item.JogoCartas;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

// Observer subject: the waiting queue notifies the first in line when the game is freed.
class ReservaTest {

    private JogoCartas umJogo() {
        return new JogoCartas("C1", "Uno", FaixaEtaria.SEIS, 54, "shedding");
    }

    @Test
    void jogoNuloEhRejeitado() {
        assertThrows(IllegalArgumentException.class, () -> new Reserva<>(null));
    }

    @Test
    void comecaVaziaEAceitaObservadores() {
        Reserva<JogoCartas> r = new Reserva<>(umJogo());
        assertTrue(r.estaVazia());
        r.adicionar(j -> { });
        assertFalse(r.estaVazia());
        assertEquals(1, r.tamanhoDaFila());
    }

    @Test
    void naoEnfileiraOMesmoObservadorDuasVezes() {
        Reserva<JogoCartas> r = new Reserva<>(umJogo());
        ObservadorDeReserva obs = j -> { };
        r.adicionar(obs);
        r.adicionar(obs);
        assertEquals(1, r.tamanhoDaFila());
    }

    @Test
    void notificaNaOrdemDeChegadaERemove() {
        JogoCartas jogo = umJogo();
        Reserva<JogoCartas> r = new Reserva<>(jogo);
        List<String> ordem = new ArrayList<>();
        r.adicionar(j -> ordem.add("o1:" + j.getCodigo()));
        r.adicionar(j -> ordem.add("o2:" + j.getCodigo()));

        r.notificarProximo();
        assertEquals(List.of("o1:C1"), ordem);
        r.notificarProximo();
        assertEquals(List.of("o1:C1", "o2:C1"), ordem);
        assertTrue(r.estaVazia());
    }

    @Test
    void notificarFilaVaziaEhViolacaoDeContrato() {
        Reserva<JogoCartas> r = new Reserva<>(umJogo());
        assertThrows(EstadoInvalidoException.class, r::notificarProximo);
    }

    @Test
    void genericoPreservaOTipoDoItem() {
        Reserva<JogoCartas> r = new Reserva<>(umJogo());
        // No cast needed: the parameterized type is preserved.
        JogoCartas j = r.jogo();
        assertEquals("C1", j.getCodigo());
    }
}
