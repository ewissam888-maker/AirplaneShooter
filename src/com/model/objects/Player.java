package com.model.objects;

import com.badlogic.gdx.math.MathUtils;

public class Player extends GameObject {
	private final int speed;
	private static final float INVINCIBLE_TIME = 1f;
	private final int maxHp;
	private int hp;
	private float invincible;   // secondes d'invincibilité restantes
	private float doubleShotTime;   // secondes de double tir restantes
	private float doubleDamageTime; // secondes de dégâts doublés restantes
	protected float directionX, directionY;
	private static final float WIDTH = 64;
	private static final float HEIGHT = 32;
	private static final float DIAGONAL = (float) (1 / Math.sqrt(2));

	public Player(float x, float y, int playerSpeed, int maxHp)
	{
		super(x, y, WIDTH, HEIGHT);
		this.speed = playerSpeed;
		this.maxHp = maxHp;
		this.hp = maxHp;
	}

	public void setDirection(float dx, float dy) {
		float f = (dx != 0 && dy != 0) ? DIAGONAL : 1f; // Sert a verifier si on avance en diagonale 
	    directionX = dx * f;
	    directionY = dy * f;
	}

	// Retire des hp, sauf pendant l'invincibilité qui suit un choc. 
	public void takeDamage(int damage) {
		if (invincible > 0 || damage <= 0) return;
		hp = Math.max(0, hp - damage);
		invincible = INVINCIBLE_TIME;
	}

	// Rend des hp, sans dépasser le maximum. 
	public void heal(int amount) {
		hp = Math.min(maxHp, hp + amount);
	}

	public void activateDoubleShot(float duration) {
		doubleShotTime = duration;
	}

	public void activateDoubleDamage(float duration) {
		doubleDamageTime = duration;
	}

	// 2 pendant le bonus, 1 sinon.
	public int getDamageMultiplier() { return doubleDamageTime > 0 ? 2 : 1; }
	public float getDoubleDamageTime() { return doubleDamageTime; }

	// Annule les bonus temporaires (changement de niveau). 
	public void clearBonuses() {
		doubleShotTime = 0;
		doubleDamageTime = 0;
	}

	public boolean hasDoubleShot() { return doubleShotTime > 0; }
	public float getDoubleShotTime() { return doubleShotTime; }
	public float getInvincibleTime() { return invincible; }

	public int getHp() { return hp; }
	public int getMaxHp() { return maxHp; }

	@Override
	public void update(float dt) {
		invincible = Math.max(0, invincible - dt);
		doubleShotTime = Math.max(0, doubleShotTime - dt);
		doubleDamageTime = Math.max(0, doubleDamageTime - dt);
		hitbox.x += directionX * speed * dt;
		hitbox.y += directionY * speed * dt;
		hitbox.x = MathUtils.clamp(hitbox.x, 0, 960 - hitbox.width);
		hitbox.y = MathUtils.clamp(hitbox.y, 0, 550 - hitbox.height);    }

}
