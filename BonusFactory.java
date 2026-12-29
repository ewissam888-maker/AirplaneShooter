package com.model.bonuses;

import java.util.HashMap;
import java.util.Map;


public class BonusFactory {
    private final Map<String, BonusEffect> prototypes = new HashMap<>();

    public void register(String name, BonusEffect prototype) {
        prototypes.put(name.toLowerCase(), prototype);
    }

    
    public BonusEffect build(String name, Float value) {
        BonusEffect prototype = prototypes.get(name.toLowerCase());
        if (prototype == null) {
            throw new IllegalArgumentException("Bonus inconnu : " + name);
        }
        return prototype.copy(value != null ? value : prototype.defaultValue());
    }
}
