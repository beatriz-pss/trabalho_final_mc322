package com.unicamp.mc322.ludoteca.model.usuario.perfil;

import com.unicamp.mc322.ludoteca.model.item.FaixaEtaria;
import com.unicamp.mc322.ludoteca.model.multa.CalculadoraDeMulta;
import com.unicamp.mc322.ludoteca.model.multa.MultaPorDiaFixa;

// Default profile. Proposal (validate with the group): 7-day loans, up to 3 at a time,
// every age rating allowed, flat daily fine.
public final class PoliticaComum implements PoliticaDeEmprestimo {

    private final CalculadoraDeMulta multa = new MultaPorDiaFixa();

    @Override
    public int prazoEmDias() {
        return 7;
    }

    @Override
    public int limiteDeEmprestimosSimultaneos() {
        return 3;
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
