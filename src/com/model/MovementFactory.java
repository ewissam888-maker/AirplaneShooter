package com.model;

import java.util.HashMap;
import java.util.Map;

/** Pluggable Factory : clone le prototype enregistré sous un nom. */
public class MovementFactory {
    private final Map<String, MovementStrategy> prototypes = new HashMap<>();

    public void register(String name, MovementStrategy prototype) {
        prototypes.put(name.toLowerCase(), prototype);
    }

    public MovementStrategy build(String name) {
        MovementStrategy prototype = prototypes.get(name.toLowerCase());
        if (prototype == null) {
            throw new IllegalArgumentException("Stratégie inconnue : " + name);
        }
        return prototype.copy();
    }
}