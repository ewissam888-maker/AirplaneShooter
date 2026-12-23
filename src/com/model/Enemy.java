package com.model;

public class Enemy extends GameObject {

    private final float speed;

    public Enemy(float x, float y, float speed) {
        super(x, y, 48, 32);
        this.speed = speed;
    }

    @Override
    public void update(float dt) {
        hitbox.x -= this.speed * dt;  
    }

    public boolean isOffScreen() {
        return hitbox.x + hitbox.width < 0;
    }
}