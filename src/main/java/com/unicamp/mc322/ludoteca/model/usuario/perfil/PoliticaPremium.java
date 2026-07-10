package com.unicamp.mc322.ludoteca.model.usuario.perfil;

import com.unicamp.mc322.ludoteca.model.item.FaixaEtaria;
import com.unicamp.mc322.ludoteca.model.multa.CalculadoraDeMulta;
import com.unicamp.mc322.ludoteca.model.multa.MultaProgressiva;

// Premium profile. Proposal (validate with the group): 14-day loans, up to 5 at a time,
// every age rating allowed, progressive fine.
public final class PoliticaPremium implements PoliticaDeEmprestimo {

    private final CalculadoraDeMulta multa = new MultaProgressiva();

    @Override
    public int prazoEmDias() {
        return 14;
    }

    @Override
    public int limiteDeEmprestimosSimultaneos() {
        return 5;
    }

    @Override
    public boolean permiteFaixaEtaria(FaixaEtaria faixaDoJogo) {
        return true;
    }

    @Override
    public CalculadoraDeMulta calculadoraDeMulta() {
        return multa;
    }
}
