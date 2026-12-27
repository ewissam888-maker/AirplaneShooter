package com.model.bonuses;

import java.util.HashMap;
import java.util.Map;

/** Pluggable Factory : crée un effet à partir du nom écrit dans Tiled. */
public class BonusFactory {
    private final Map<String, BonusEffect> prototypes = new HashMap<>();

    public void register(String name, BonusEffect prototype) {
        prototypes.put(name.toLowerCase(), prototype);
    }

    /** @param value valeur lue dans Tiled, ou null pour la valeur par défaut. */
    public BonusEffect build(String name, Float value) {
        BonusEffect prototype = prototypes.get(name.toLowerCase());
        if (prototype == null) {
            throw new IllegalArgumentException("Bonus inconnu : " + name);
        }
        return prototype.copy(value != null ? value : prototype.defaultValue());
    }
}
