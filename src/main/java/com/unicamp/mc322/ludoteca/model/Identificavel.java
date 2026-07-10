package com.unicamp.mc322.ludoteca.model;

// Interface: unique-identity contract shared by all entities, consumed by the generic repository.
public interface Identificavel {

    // Unique business code of the entity (never null/blank once created).
    String getCodigo();
}
