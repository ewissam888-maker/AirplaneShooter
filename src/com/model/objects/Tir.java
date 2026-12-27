package com.model.objects;

public class Tir extends GameObject{

	private static final float SPEED = 600; // Vitesse tir du joueur
	private static final int DAMAGE = 10;   // Dégâts de base du joueur
	private final float speed; // Vitesse du joueur ou celle du boss
	private int damage;


	// Deux constructeurs Java reconnait lequel utiliser selon le nb arguments


	public Tir(float x,float y) // Tir du joueur : On appelle le constructeur à 4 arg
	{
		this(x, y, SPEED, DAMAGE);
	}

	public Tir(float x, float y, float speed, int damage) // Tir du boss
	{
		super(x, y, 12, 4);
		this.speed = speed;
		this.damage = damage;
	}

	@Override
	public void update(float dt) {
		hitbox.x += dt * speed;

	}

	public int getDamage() { return damage; }

	public boolean isOffScreen() {
		if (hitbox.x >= 960)
		{
			return true;
		}
		return false;
	}
	
	public static float getBaseSpeed()  { return SPEED; }
	public static int getBaseDamage()   { return DAMAGE; }
}
