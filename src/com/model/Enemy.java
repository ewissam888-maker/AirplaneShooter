package com.model;

public class Enemy extends GameObject {

    private final float speed;
    private final MovementStrategy movement;

    public Enemy(float x, float y, float speed) {
        this(x, y, speed, new StraightMovement());
    }

    public Enemy(float x, float y, float speed, MovementStrategy movement) {
        super(x, y, 48, 32);
        this.speed = speed;
        this.movement = movement;
    }

    @Override
    public void update(float dt) {
        movement.move(hitbox, speed, dt);
    }

    public boolean isOffScreen() {
        return hitbox.x + hitbox.width < 0;
    }
}