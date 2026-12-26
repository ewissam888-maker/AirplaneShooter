package com.model;

import java.util.HashMap;
import java.util.Map;


public class MovementFactory {
    private final Map<String, MovementStrategy> prototypes = new HashMap<>();
    

    public void register(String name, MovementStrategy prototype) {
        prototypes.put(name.toLowerCase(), prototype);
    }


    public MovementStrategy build(String name) {
    	// Choisir dans quel dico on travaille
    	MovementStrategy Actualprototype =prototypes.get(name.toLowerCase());
    	
    	
    	
        if (Actualprototype == null) {
            throw new IllegalArgumentException("Stratégie inconnue : " + name);
        }
        return Actualprototype.copy();
    }
}