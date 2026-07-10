package com.unicamp.mc322.ludoteca.model.multa;

import com.unicamp.mc322.ludoteca.model.Emprestavel;
import java.math.BigDecimal;

// Strategy: a flat fine per day late. Proposal (validate with the group): R$ 2.00 per day.
public final class MultaPorDiaFixa implements CalculadoraDeMulta {

    private static final BigDecimal VALOR_POR_DIA = new BigDecimal("2.00");

    @Override
    public BigDecimal calcular(long diasDeAtraso, Emprestavel jogo) {
        // On time (or somehow negative) -> nothing owed. The jogo is ignored by this flat rule,
        // but the parameter is there so a variant could charge more for a given game type.
        if (diasDeAtraso <= 0) {
            return BigDecimal.ZERO;
        }
        return VALOR_POR_DIA.multiply(BigDecimal.valueOf(diasDeAtraso));
    }
}
