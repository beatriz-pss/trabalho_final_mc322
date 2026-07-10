package com.unicamp.mc322.ludoteca.model.emprestimo;

import com.unicamp.mc322.ludoteca.model.Identificavel;
import com.unicamp.mc322.ludoteca.model.Emprestavel;
import com.unicamp.mc322.ludoteca.model.usuario.Membro;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Classe que liga a pessoa ao jogo. É um agregado simples, sem máquina de estado.
public class Emprestimo implements Identificavel {
    
    private String codigo;
    private Membro membro;
    private Emprestavel jogo;
    private LocalDate dataInicio;
    private LocalDate dataPrevista;
    private LocalDate dataDevolucao;

    // Construtor já valida tudo pra não deixar criar empréstimo com dado faltando ou errado
    public Emprestimo(String codigo, Membro membro, Emprestavel jogo, LocalDate dataInicio, LocalDate dataPrevista) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("O código do empréstimo não pode ser vazio.");
        }
        if (membro == null || jogo == null) {
            throw new IllegalArgumentException("O membro e o jogo não podem ser nulos.");
        }
        if (dataInicio == null || dataPrevista == null) {
            throw new IllegalArgumentException("As datas de início e previsão não podem ser nulas.");
        }
        if (dataPrevista.isBefore(dataInicio)) {
            throw new IllegalArgumentException("A data prevista de devolução não pode ser anterior à data de início.");
        }

        this.codigo = codigo;
        this.membro = membro;
        this.jogo = jogo;
        this.dataInicio = dataInicio;
        this.dataPrevista = dataPrevista;
        this.dataDevolucao = null; // Inicia nulo porque o jogo ainda não foi devolvido
    }

    @Override
    public String getCodigo() {
        return this.codigo;
    }

    // Calcula os dias de atraso. Retorna 0 se estiver em dia.
    public long diasDeAtraso(LocalDate hoje) {
        if (hoje.isBefore(dataPrevista) || hoje.isEqual(dataPrevista)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dataPrevista, hoje);
    }

    // Retorna verdadeiro ou falso dependendo do cálculo de atraso.
    public boolean estaAtrasado(LocalDate hoje) {
        return diasDeAtraso(hoje) > 0;
    }

    // Registra a devolução preenchendo a data que estava nula.
    public void registrarDevolucao(LocalDate hoje) {
        if (hoje.isBefore(dataInicio)) {
            throw new IllegalArgumentException("A data de devolução não pode ser anterior à data de início.");
        }
        this.dataDevolucao = hoje;
    }

    // Estende o prazo previsto do empréstimo.
    public void renovar(int dias) {
        if (dias <= 0) {
            throw new IllegalArgumentException("A quantidade de dias para renovação deve ser positiva.");
        }
        this.dataPrevista = this.dataPrevista.plusDays(dias);
    }

    // Getters para que o ServicoDeEmprestimo possa consultar essas informações depois
    public Membro getMembro() { return this.membro; }
    public Emprestavel getJogo() { return this.jogo; }
    public LocalDate getDataPrevista() { return this.dataPrevista; }
}