package com.unicamp.mc322.ludoteca.model.item.estado;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.unicamp.mc322.ludoteca.model.exception.EstadoInvalidoException;
import org.junit.jupiter.api.Test;

// State machine of a copy (Section 8): each state only answers for its own valid transitions;
// anything off the table is a contract violation and throws EstadoInvalidoException.
class EstadoDeCirculacaoTest {

    // --- Disponivel ---

    @Test
    void disponivelEstaDisponivel() {
        assertTrue(new Disponivel().estaDisponivel());
    }

    @Test
    void disponivelEmprestarVaiParaEmprestado() {
        EstadoDeCirculacao proximo = new Disponivel().emprestar();
        assertEquals("Emprestado", proximo.nome());
        assertFalse(proximo.estaDisponivel());
    }

    @Test
    void disponivelDevolverEhIlegal() {
        assertThrows(EstadoInvalidoException.class, () -> new Disponivel().devolver(true));
    }

    @Test
    void disponivelRepararEhIlegal() {
        assertThrows(EstadoInvalidoException.class, () -> new Disponivel().repararConcluido());
    }

    // --- Emprestado ---

    @Test
    void emprestadoNaoEstaDisponivel() {
        assertFalse(new Emprestado().estaDisponivel());
    }

    @Test
    void emprestadoDevolverCompletoVaiParaDisponivel() {
        assertEquals("Disponivel", new Emprestado().devolver(true).nome());
    }

    @Test
    void emprestadoDevolverIncompletoVaiParaManutencao() {
        assertEquals("EmManutencao", new Emprestado().devolver(false).nome());
    }

    @Test
    void emprestadoEmprestarEhIlegal() {
        assertThrows(EstadoInvalidoException.class, () -> new Emprestado().emprestar());
    }

    @Test
    void emprestadoRepararEhIlegal() {
        assertThrows(EstadoInvalidoException.class, () -> new Emprestado().repararConcluido());
    }

    // --- EmManutencao ---

    @Test
    void manutencaoNaoEstaDisponivel() {
        assertFalse(new EmManutencao().estaDisponivel());
    }

    @Test
    void manutencaoRepararVaiParaDisponivel() {
        assertEquals("Disponivel", new EmManutencao().repararConcluido().nome());
    }

    @Test
    void manutencaoEmprestarEhIlegal() {
        assertThrows(EstadoInvalidoException.class, () -> new EmManutencao().emprestar());
    }

    @Test
    void manutencaoDevolverEhIlegal() {
        assertThrows(EstadoInvalidoException.class, () -> new EmManutencao().devolver(true));
    }
}
