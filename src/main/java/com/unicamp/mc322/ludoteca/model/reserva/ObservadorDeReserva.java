package com.unicamp.mc322.ludoteca.model.reserva;

import com.unicamp.mc322.ludoteca.model.Emprestavel;

// Observer: something that wants to be told when a reserved game becomes available again.
// Implemented by Membro; lets the reservation queue notify without knowing who reacts.
public interface ObservadorDeReserva {

    // Reaction to "your reserved game is back on the shelf".
    void aoLiberarJogo(Emprestavel jogo);
}
