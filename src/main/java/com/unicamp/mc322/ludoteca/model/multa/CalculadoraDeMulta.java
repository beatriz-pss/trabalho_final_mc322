package com.unicamp.mc322.ludoteca.model.multa;

import com.unicamp.mc322.ludoteca.model.Emprestavel;
import java.math.BigDecimal;

// Strategy: computes the fine for a late return. Each formula lives behind this contract,
// so the service depends on the abstraction, not on any concrete charging rule.
// Monetary values use BigDecimal (never double) and are never negative.
public interface CalculadoraDeMulta {

    // Fine owed for a return that is diasDeAtraso days late (0 days -> zero fine).
    // The returned item is passed in so a strategy may also vary the charge by game type.
    BigDecimal calcular(long diasDeAtraso, Emprestavel jogo);
}
