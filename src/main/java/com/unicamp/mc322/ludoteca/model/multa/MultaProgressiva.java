package com.unicamp.mc322.ludoteca.model.multa;

import com.unicamp.mc322.ludoteca.model.Emprestavel;
import java.math.BigDecimal;

// Strategy: an escalating fine. Proposal (validate with the group): R$ 1.00/day for the first
// 3 days, R$ 3.00/day from the 4th day on. The escalation discourages long delays.
public final class MultaProgressiva implements CalculadoraDeMulta {

    private static final int DIAS_INICIAIS = 3;
    private static final BigDecimal TAXA_INICIAL = new BigDecimal("1.00");
    private static final BigDecimal TAXA_AGRAVADA = new BigDecimal("3.00");

    @Override
    public BigDecimal calcular(long diasDeAtraso, Emprestavel jogo) {
        if (diasDeAtraso <= 0) {
            return BigDecimal.ZERO;
        }
        long diasIniciais = Math.min(diasDeAtraso, DIAS_INICIAIS);
        long diasAgravados = Math.max(0, diasDeAtraso - DIAS_INICIAIS);
        return TAXA_INICIAL.multiply(BigDecimal.valueOf(diasIniciais))
                .add(TAXA_AGRAVADA.multiply(BigDecimal.valueOf(diasAgravados)));
    }
}
