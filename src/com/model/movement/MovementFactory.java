package com.model.movement;

import java.util.HashMap;
import java.util.Map;


public class MovementFactory {
    private final Map<String, MovementStrategy> prototypes = new HashMap<>();
    private final Map<String, MovementStrategy> Bossprototypes = new HashMap<>();
    // Ajout d'un dico pour stocker les mouvements pour les boss
    

    public void register(String name, MovementStrategy prototype) {
        prototypes.put(name.toLowerCase(), prototype);
    }
    
    public void Bossregister(String name, MovementStrategy prototype) {
        Bossprototypes.put(name.toLowerCase(), prototype);
    }

    public MovementStrategy build(String name, boolean isBoss) {
    	// Choisir dans quel dico on travaille
    	MovementStrategy Actualprototype = isBoss ? Bossprototypes.get(name.toLowerCase()) : prototypes.get(name.toLowerCase());
    	
    	
    	
        if (Actualprototype == null) {
            throw new IllegalArgumentException("Stratégie inconnue : " + name);
        }
        return Actualprototype.copy();
    }
}