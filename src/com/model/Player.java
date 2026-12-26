package com.model;

import com.badlogic.gdx.math.MathUtils;

public class Player extends GameObject {
	private final int SPEED;
	private static final float INVINCIBLE_TIME = 1f;
	private final int maxHp;
	private int hp;
	private float invincible;   // secondes d'invincibilité restantes
	protected float directionX, directionY;
	private static final float WIDTH = 64;
	private static final float HEIGHT = 32;
	
	public Player(float x, float y, int playerSpeed, int maxHp)
	{
		super(x, y, WIDTH, HEIGHT);
		this.SPEED = playerSpeed;
		this.maxHp = maxHp;
		this.hp = maxHp;
	}
	
	public void setDirection(float dx, float dy) {
        directionX = dx;
        directionY = dy;
    }

	/** Retire des hp, sauf pendant l'invincibilité qui suit un choc. */
	public void takeDamage(int damage) {
		if (invincible > 0) return;
		hp = Math.max(0, hp - damage);
		invincible = INVINCIBLE_TIME;
	}

	public int getHp() { return hp; }
	public int getMaxHp() { return maxHp; }
	
	@Override
    public void update(float dt) {
		invincible = Math.max(0, invincible - dt);
        hitbox.x += directionX * SPEED * dt;
        hitbox.y += directionY * SPEED * dt;
        hitbox.x = MathUtils.clamp(hitbox.x, 0, 960 - hitbox.width);
        hitbox.y = MathUtils.clamp(hitbox.y, 0, 600 - hitbox.height);
    }
	
}
