package com.unicamp.mc322.ludoteca.model.servico;

import com.unicamp.mc322.ludoteca.model.Emprestavel;
import com.unicamp.mc322.ludoteca.model.usuario.Membro;
import com.unicamp.mc322.ludoteca.model.emprestimo.Emprestimo;
import com.unicamp.mc322.ludoteca.infra.Repositorio;
import com.unicamp.mc322.ludoteca.model.multa.CalculadoraDeMulta;
import com.unicamp.mc322.ludoteca.model.exception.EmprestimoNaoPermitidoException;
import java.time.LocalDate;
import java.util.Optional;
import java.math.BigDecimal;
import com.unicamp.mc322.ludoteca.model.exception.EstadoInvalidoException;
import com.unicamp.mc322.ludoteca.model.exception.JogoIncompletoException;
import java.util.Map;
import java.util.HashMap;
import com.unicamp.mc322.ludoteca.model.reserva.Reserva;

public class ServicoDeEmprestimo {

    // Dependências da classe (injetadas via construtor pra evitar acoplamento)
    private Repositorio<Emprestavel> repositorioJogo;
    private Repositorio<Membro> repositorioMembro;
    private Repositorio<Emprestimo> repositorioEmprestimo;
    private CalculadoraDeMulta calculadoraDeMulta;
    private Map<String, Reserva<Emprestavel>> filasDeEspera = new HashMap<>();


    public ServicoDeEmprestimo(
            Repositorio<Emprestavel> repositorioJogo, 
            Repositorio<Membro> repositorioMembro, 
            Repositorio<Emprestimo> repositorioEmprestimo, 
            CalculadoraDeMulta calculadoraDeMulta) {
        
        this.repositorioJogo = repositorioJogo;
        this.repositorioMembro = repositorioMembro;
        this.repositorioEmprestimo = repositorioEmprestimo;
        this.calculadoraDeMulta = calculadoraDeMulta;
    }

    public void emprestar(String codMembro, String codJogo) throws EmprestimoNaoPermitidoException {
        
        // Tenta achar a pessoa e o jogo. Se não existir, aborta logo de cara.
        Membro membro = repositorioMembro.buscarPorCodigo(codMembro)
            .orElseThrow(() -> new EmprestimoNaoPermitidoException("Membro não encontrado no sistema."));
            
        Emprestavel jogo = repositorioJogo.buscarPorCodigo(codJogo)
            .orElseThrow(() -> new EmprestimoNaoPermitidoException("Jogo não encontrado no acervo."));

        // Checagens Fail-Fast das regras da ludoteca
        if (!membro.podeEmprestar()) {
            throw new EmprestimoNaoPermitidoException("Empréstimo recusado: Membro suspenso, com multa ou limite atingido.");
        }
        
        // Verifica se a idade da pessoa bate com a do jogo
        if (!membro.getPolitica().permiteFaixaEtaria(jogo.faixaEtaria())) {
            throw new EmprestimoNaoPermitidoException("Empréstimo recusado: Faixa etária não permitida para o perfil do membro.");
        }

        if (!jogo.estaDisponivel()) {
            throw new EmprestimoNaoPermitidoException("Jogo indisponível. Sugerimos entrar na fila de reserva.");
        }

        //Alterações de estado: O jogo atualiza seu próprio estado internamente
        jogo.emprestar();
        
        LocalDate hoje = LocalDate.now();
        int prazoEmDias = membro.getPolitica().prazoEmDias();
        LocalDate dataPrevista = hoje.plusDays(prazoEmDias);
        
        //Monta um ID único pra esse empréstimo
        String codEmprestimo = codMembro + "-" + codJogo + "-" + hoje.toString();
        
        Emprestimo novoEmprestimo = new Emprestimo(codEmprestimo, membro, jogo, hoje, dataPrevista);
        
        //Atualiza o contador de empréstimos ativos da pessoa
        membro.registrarEmprestimo();

        //Salva tudo no banco de dados
        repositorioJogo.salvar(jogo);
        repositorioMembro.salvar(membro);
        repositorioEmprestimo.salvar(novoEmprestimo);
    }

    public void devolver(String codEmprestimo, int componentesDevolvidos) throws JogoIncompletoException {
        
        // Busca o empréstimo (se não achar, lança um erro avisando que o estado é inválido)
        Emprestimo emprestimo = repositorioEmprestimo.buscarPorCodigo(codEmprestimo)
            .orElseThrow(() -> new EstadoInvalidoException("Empréstimo não encontrado ou já finalizado."));

        LocalDate hoje = LocalDate.now();
        Emprestavel jogo = emprestimo.getJogo();
        Membro membro = emprestimo.getMembro();

        // Confere se teve atraso. Se sim, cobra a multa e já suspende o membro
        long diasAtraso = emprestimo.diasDeAtraso(hoje);
        if (diasAtraso > 0) {
            BigDecimal multa = calculadoraDeMulta.calcular(diasAtraso, jogo);
            membro.aplicarMulta(multa);
            membro.suspender();
        }

        // Tenta fazer a devolução conferindo o número de peças
        try {
            jogo.devolver(componentesDevolvidos);
            
            // Se deu tudo certo (voltou completo), a devolução é registrada
            emprestimo.registrarDevolucao(hoje);
            membro.registrarDevolucao();
            
            // Se o jogo voltou completo (está Disponível), avisa o próximo da fila
            Reserva<Emprestavel> fila = filasDeEspera.get(jogo.getCodigo());
            if (fila != null && !fila.estaVazia() && jogo.estaDisponivel()) {
                fila.notificarProximo();
            }

        } catch (JogoIncompletoException e) {
            // Se o jogo estiver incompleto, ele lança esse erro. 
            // O serviço captura o erro, atualiza os registros e o jogo vai para manutenção.
            emprestimo.registrarDevolucao(hoje);
            membro.registrarDevolucao();
            
            // Salva as mudanças antes de repassar o BO pra interface mostrar o erro
            repositorioJogo.salvar(jogo);
            repositorioMembro.salvar(membro);
            repositorioEmprestimo.salvar(emprestimo);
            
            throw e; // Repassa o erro para a interface de usuário mostrar que faltam peças
        }

        //Salvar todas as alterações
        repositorioJogo.salvar(jogo);
        repositorioMembro.salvar(membro);
        repositorioEmprestimo.salvar(emprestimo);
    }

    public void reservar(String codMembro, String codJogo) throws EmprestimoNaoPermitidoException {
        
        Membro membro = repositorioMembro.buscarPorCodigo(codMembro)
            .orElseThrow(() -> new IllegalArgumentException("Membro não encontrado."));
            
        Emprestavel jogo = repositorioJogo.buscarPorCodigo(codJogo)
            .orElseThrow(() -> new IllegalArgumentException("Jogo não encontrado."));

        // Se o jogo tá na prateleira, não faz sentido reservar, tem que emprestar direto
        if (jogo.estaDisponivel()) {
            throw new EmprestimoNaoPermitidoException("O jogo está disponível na prateleira. Não é possível reservar, faça o empréstimo direto.");
        }

        Reserva<Emprestavel> fila = filasDeEspera.computeIfAbsent(codJogo, k -> new Reserva<>(jogo));
        fila.adicionar(membro);

    }

    public void renovar(String codEmprestimo) throws EmprestimoNaoPermitidoException {
        
        Emprestimo emprestimo = repositorioEmprestimo.buscarPorCodigo(codEmprestimo)
            .orElseThrow(() -> new IllegalArgumentException("Empréstimo não encontrado."));

        String idJogo = emprestimo.getJogo().getCodigo();
        Reserva<Emprestavel> fila = filasDeEspera.get(idJogo);

        // Se a fila existe e não está vazia, o erro estoura e impede a renovação
        if (fila != null && !fila.estaVazia()) {
            throw new EmprestimoNaoPermitidoException("Renovação recusada: tem gente na fila de reserva.");
        }

        // Se não houver fila, o empréstimo é renovado com base no perfil da pessoa
        int prazo = emprestimo.getMembro().getPolitica().prazoEmDias();
        emprestimo.renovar(prazo);
        
        repositorioEmprestimo.salvar(emprestimo);
    }
}

