package com.unicamp.mc322.ludoteca.infra;

import com.unicamp.mc322.ludoteca.model.Identificavel;
import java.util.List;
import java.util.Optional;

// Generic persistence boundary (a "border wall"): save/find/list/remove for any entity
// with a unique code. The domain depends on this contract, never on the file/JSON backend.
// The bound <T extends Identificavel> keeps the key type-safe and avoids unchecked casts.
public interface Repositorio<T extends Identificavel> {

    // Insert or update the entity, keyed by its getCodigo().
    void salvar(T entidade);

    // Look up by unique code; empty when there is no match.
    Optional<T> buscarPorCodigo(String codigo);

    // Snapshot of every stored entity.
    List<T> listarTodos();

    // Remove by code; true when something was actually removed.
    boolean remover(String codigo);
}
