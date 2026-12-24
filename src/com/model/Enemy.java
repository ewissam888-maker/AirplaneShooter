package com.model;

public class Enemy extends GameObject {

    private final float speed;
    private final MovementStrategy movement;
    private final String skin;

    public Enemy(float x, float y, float speed, MovementStrategy movement, String skin) {
        super(x, y, 48, 32);
        this.speed = speed;
        this.movement = movement;
        this.skin = skin;
    }

    @Override
    public void update(float dt) {
        movement.move(hitbox, speed, dt);
    }

    public boolean isOffScreen() {
        return hitbox.x + hitbox.width < 0;
    }

    public String getSkin() { return skin; }
}