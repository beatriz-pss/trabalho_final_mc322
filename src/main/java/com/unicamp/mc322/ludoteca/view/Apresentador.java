package com.unicamp.mc322.ludoteca.view;

// Output boundary (a "border wall"): shows messages to the user, with no business rule.
// Swapping the CLI for a GUI is a matter of a new implementation, not a core change.
public interface Apresentador {

    // Show a normal message to the user.
    void mostrar(String mensagem);

    // Show an error message to the user.
    void mostrarErro(String mensagem);
}
