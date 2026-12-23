package com.model;

import com.badlogic.gdx.math.MathUtils;

public class Player extends GameObject {
	private final int SPEED;
	protected float directionX, directionY;
	private static final float WIDTH = 64;
	private static final float HEIGHT = 32;
	
	public Player(float x, float y, int playerSpeed)
	{
		super(x, y, WIDTH, HEIGHT);
		this.SPEED = playerSpeed;
		
	}
	
	public void setDirection(float dx, float dy) {
        directionX = dx;
        directionY = dy;
    }
	
	
	@Override
    public void update(float dt) {
        hitbox.x += directionX * SPEED * dt;
        hitbox.y += directionY * SPEED * dt;
        hitbox.x = MathUtils.clamp(hitbox.x, 0, 960 - hitbox.width);
        hitbox.y = MathUtils.clamp(hitbox.y, 0, 600 - hitbox.height);
    }
	
}
