package com.model.movement;

import java.util.HashMap;
import java.util.Map;



public class MovementFactory {
	// Ici on differencie les mouv des ennemis et ceux du boss
    private final Map<String, MovementStrategy> prototypes = new HashMap<>();
    private final Map<String, MovementStrategy> bossPrototypes = new HashMap<>();
    
    

    public void register(String name, MovementStrategy prototype) {
        prototypes.put(name.toLowerCase(), prototype);
    }
    
    public void registerBoss(String name, MovementStrategy prototype) {
        bossPrototypes.put(name.toLowerCase(), prototype);
    }

    public MovementStrategy build(String name, boolean isBoss) {
    	// Choisir dans quel dico on travaille
    	MovementStrategy prototype = isBoss ? bossPrototypes.get(name.toLowerCase()) : prototypes.get(name.toLowerCase());
    	
    	
    	
        if (prototype == null) {
            throw new IllegalArgumentException("Stratégie inconnue : " + name);
        }
        return prototype.copy();
    }
}