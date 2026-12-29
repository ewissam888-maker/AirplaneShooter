package com.model.shoot;

import java.util.HashMap;
import java.util.Map;

public class ShootFactory {
    private final Map<String, ShootStrategy> prototypes = new HashMap<>();

    public void register(String name, ShootStrategy prototype) {
        prototypes.put(name.toLowerCase(), prototype);
    }

    public ShootStrategy build(String name) {
        ShootStrategy prototype = prototypes.get(name.toLowerCase());
        if (prototype == null) {
            throw new IllegalArgumentException("Type de tir inconnu : " + name);
        }
        return prototype.copy();
    }
}