package com.unicamp.mc322.ludoteca.model.usuario.perfil;

import com.unicamp.mc322.ludoteca.model.item.FaixaEtaria;
import com.unicamp.mc322.ludoteca.model.multa.CalculadoraDeMulta;
import com.unicamp.mc322.ludoteca.model.multa.MultaPorDiaFixa;

// Child profile. Proposal (validate with the group): 7-day loans, up to 2 at a time,
// flat daily fine, and games rated above 12 (QUATORZE, DEZOITO) are blocked.
public final class PoliticaInfantil implements PoliticaDeEmprestimo {

    private static final int IDADE_MAXIMA_PERMITIDA = 12;

    private final CalculadoraDeMulta multa = new MultaPorDiaFixa();

    @Override
    public int prazoEmDias() {
        return 7;
    }

    @Override
    public int limiteDeEmprestimosSimultaneos() {
        return 2;
    }

    @Override
    public boolean permiteFaixaEtaria(FaixaEtaria faixaDoJogo) {
        // Allows LIVRE, SEIS, OITO, DEZ, DOZE; blocks QUATORZE and DEZOITO.
        return faixaDoJogo.idadeMinima() <= IDADE_MAXIMA_PERMITIDA;
    }

    @Override
    public CalculadoraDeMulta calculadoraDeMulta() {
        return multa;
    }
}
