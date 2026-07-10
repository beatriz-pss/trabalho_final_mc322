package com.unicamp.mc322.ludoteca.model.usuario.perfil;

import com.unicamp.mc322.ludoteca.model.item.FaixaEtaria;
import com.unicamp.mc322.ludoteca.model.multa.CalculadoraDeMulta;

// Strategy: the loan policy of a member profile (due period, simultaneous-loan limit,
// allowed age ratings and the fine rule). Swapping profiles is injection, not an `if (perfil == ...)`.
public interface PoliticaDeEmprestimo {

    // Number of days a loan lasts for this profile.
    int prazoEmDias();

    // How many games this profile may hold on loan at the same time.
    int limiteDeEmprestimosSimultaneos();

    // Whether this profile may borrow a game of the given age rating.
    boolean permiteFaixaEtaria(FaixaEtaria faixaDoJogo);

    // The fine strategy of this profile. This is how the fine varies "by profile" (Section 1 of
    // the plan): each profile owns its charging rule, so the service never branches on the perfil.
    // NOTE: this method extends the Section 5.2 contract - flag to the group (Parts B/D).
    CalculadoraDeMulta calculadoraDeMulta();
}
