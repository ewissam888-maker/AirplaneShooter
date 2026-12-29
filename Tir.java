package com.model.objects;

public class Tir extends GameObject {

	private static final float SPEED = 600; // Vitesse tir du joueur
	private static final int DAMAGE = 10;   // Dégâts de base du joueur
	private final float speed; 
	private final float speedY; // 0 pour un tir horizontal
	private int damage;

	public Tir(float x, float y, float speed, int damage) // Tir horizontale
	{
		this(x, y, speed, 0, damage);
	}
	
	
	public Tir(float x, float y, float speed, float speedY, int damage) // Tir en diagonale
	{
		super(x, y, 12, 4);
		this.speed = speed;
		this.speedY = speedY;
		this.damage = damage;
	}

	@Override
	public void update(float dt) {
		hitbox.x += speed * dt;
	    hitbox.y += speedY * dt;
	}

	public int getDamage() { return damage; }

	public boolean isOffScreen() {
		return hitbox.x >= 960 || hitbox.x + hitbox.width <= 0
	            || hitbox.y >= 600 || hitbox.y + hitbox.height <= 0;
	}

	public static float getBaseSpeed()  { return SPEED; }
	public static int getBaseDamage()   { return DAMAGE; }
}
