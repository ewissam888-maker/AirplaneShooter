package com.model.movement;

import com.badlogic.gdx.math.Rectangle;



// Mouvement rectiligne
public class StraightMovement implements MovementStrategy {
    @Override
    public void move(Rectangle hitbox, float speed, float dt) {
        hitbox.x -= speed * dt;
    }
    @Override
    public MovementStrategy copy() { return new StraightMovement(); }
}