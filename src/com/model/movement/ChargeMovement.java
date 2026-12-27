package com.model.movement;

import com.badlogic.gdx.math.Rectangle;

/** Approche lentement, marque une pause, puis fonce. */
public class ChargeMovement implements MovementStrategy {
    private static final float APPROACH_TIME = 1.5f;
    private static final float PAUSE_TIME = 0.6f;

    private float time;

    @Override
    public void move(Rectangle hitbox, float speed, float dt) {
        // le chrono démarre quand l'ennemi apparaît à l'écran (largeur 960)
        if (hitbox.x > 960) {
            hitbox.x -= speed * dt;
            return;
        }
        time += dt;
        if (time < APPROACH_TIME) {
            hitbox.x -= speed * 0.5f * dt;
        } else if (time >= APPROACH_TIME + PAUSE_TIME) {
            hitbox.x -= speed * 3 * dt;
        }
    }

    @Override
    public MovementStrategy copy() { return new ChargeMovement(); }
}