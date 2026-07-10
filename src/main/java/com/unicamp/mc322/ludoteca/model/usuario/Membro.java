package com.unicamp.mc322.ludoteca.model.usuario;

import com.unicamp.mc322.ludoteca.model.Emprestavel;
import com.unicamp.mc322.ludoteca.model.Identificavel;
import com.unicamp.mc322.ludoteca.model.exception.EstadoInvalidoException;
import com.unicamp.mc322.ludoteca.model.item.FaixaEtaria;
import com.unicamp.mc322.ludoteca.model.reserva.ObservadorDeReserva;
import com.unicamp.mc322.ludoteca.model.usuario.perfil.PoliticaDeEmprestimo;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Member: a rich state machine (active/suspended, loans, fines), NOT a bag of getters/setters.
// It is also the Observer that reacts when a reserved game becomes available.
// Tell, Don't Ask: it answers questions about itself and delegates policy rules to its
// PoliticaDeEmprestimo, which stays private (no getPolitica() leak that would invite Feature Envy).
public final class Membro implements Identificavel, ObservadorDeReserva {

    private final String codigo;
    private final String nome;
    private final int idade;
    private final PoliticaDeEmprestimo politica;

    private boolean suspenso;
    private BigDecimal multaPendente;
    private int emprestimosAtivos;
    private final List<String> avisosDeReserva = new ArrayList<>();

    public Membro(String codigo, String nome, int idade, PoliticaDeEmprestimo politica) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("codigo must not be blank");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("nome must not be blank");
        }
        if (idade < 0) {
            throw new IllegalArgumentException("idade must be >= 0");
        }
        if (politica == null) {
            throw new IllegalArgumentException("politica must not be null");
        }
        this.codigo = codigo;
        this.nome = nome;
        this.idade = idade;
        this.politica = politica;
        this.suspenso = false;
        this.multaPendente = BigDecimal.ZERO;
        this.emprestimosAtivos = 0;
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    // --- Loan eligibility (Tell, Don't Ask: whole questions, not exposed internals) ---

    // Active, below the profile's simultaneous limit and with no pending fine.
    public boolean podeEmprestar() {
        return !suspenso
                && multaPendente.signum() == 0
                && emprestimosAtivos < politica.limiteDeEmprestimosSimultaneos();
    }

    // May this member borrow a game of the given rating? The profile must allow the rating AND
    // the member's real age must meet its minimum (richer than the plan's profile-only check).
    public boolean permiteFaixaEtaria(FaixaEtaria faixaDoJogo) {
        return politica.permiteFaixaEtaria(faixaDoJogo) && faixaDoJogo.permiteIdade(idade);
    }

    // Loan period granted by this member's profile (used by the service to set the due date).
    public int prazoDeEmprestimo() {
        return politica.prazoEmDias();
    }

    // Fine for a late return, charged by this member's profile strategy (varies "by profile").
    public BigDecimal calcularMulta(long diasDeAtraso, Emprestavel jogo) {
        return politica.calculadoraDeMulta().calcular(diasDeAtraso, jogo);
    }

    // --- State changes (behaviour, never a public setter that breaks an invariant) ---

    public void registrarEmprestimo() {
        if (emprestimosAtivos >= politica.limiteDeEmprestimosSimultaneos()) {
            throw new EstadoInvalidoException(
                    "member '" + codigo + "' is already at the simultaneous-loan limit");
        }
        emprestimosAtivos++;
    }

    public void registrarDevolucao() {
        if (emprestimosAtivos <= 0) {
            throw new EstadoInvalidoException(
                    "member '" + codigo + "' has no active loans to return");
        }
        emprestimosAtivos--;
    }

    public void aplicarMulta(BigDecimal valor) {
        if (valor == null || valor.signum() < 0) {
            throw new IllegalArgumentException("fine amount must not be null or negative");
        }
        multaPendente = multaPendente.add(valor);
    }

    public void quitarMulta() {
        multaPendente = BigDecimal.ZERO;
    }

    public void suspender() {
        suspenso = true;
    }

    // Reactivation requires the fine to be settled first (Section 7.5).
    public void reativar() {
        if (multaPendente.signum() > 0) {
            throw new EstadoInvalidoException(
                    "cannot reactivate member '" + codigo + "' with a pending fine");
        }
        suspenso = false;
    }

    public boolean estaSuspenso() {
        return suspenso;
    }

    public BigDecimal multaPendente() {
        return multaPendente;
    }

    public int emprestimosAtivos() {
        return emprestimosAtivos;
    }

    // --- Observer reaction ---

    @Override
    public void aoLiberarJogo(Emprestavel jogo) {
        // Model stays pure (no view import): record the notice; the CLI drains it later.
        avisosDeReserva.add("Jogo '" + jogo.getTitulo() + "' que voce reservou esta disponivel.");
    }

    // Read-and-clear the pending reservation notices, for the CLI to display.
    public List<String> coletarAvisos() {
        List<String> copia = List.copyOf(avisosDeReserva);
        avisosDeReserva.clear();
        return copia;
    }

    // Identity by unique code (entity semantics): needed for repositories and reservation dedup.
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Membro outro && codigo.equals(outro.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}
