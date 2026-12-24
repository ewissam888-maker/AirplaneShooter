package com.model;

import com.badlogic.gdx.math.Rectangle;

public interface MovementStrategy {
    void move(Rectangle hitbox, float speed, float dt);
}