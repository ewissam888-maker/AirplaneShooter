package com.model.movement;

import com.badlogic.gdx.math.Rectangle;

public interface MovementStrategy {
    void move(Rectangle hitbox, float speed, float dt);
    /** Renvoie un nouvel objet du même type pour la factory */
    MovementStrategy copy();
}