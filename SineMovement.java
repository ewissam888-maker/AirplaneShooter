package com.model.movement;

import com.badlogic.gdx.math.Rectangle;


// Mouvement sinusoïdal
public class SineMovement implements MovementStrategy {
    private float time;

    @Override
    public void move(Rectangle hitbox, float speed, float dt) {
        time += dt;
        hitbox.x -= speed * dt;
        hitbox.y += (float) Math.cos(time * 3) * 120 * dt;
    }
    @Override
    public MovementStrategy copy() { return new SineMovement(); }
}