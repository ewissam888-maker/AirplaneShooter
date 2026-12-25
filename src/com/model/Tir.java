package com.model;

public class Tir extends GameObject{
	
	private static final float SPEED = 600;
    private int damage;
	
	public Tir(float x,float y)
	{
		super(x,y,12,4);
        this.damage=10;
	}
	
	@Override
    public void update(float dt) {
        hitbox.x += dt * SPEED;
        
    }

    public int getDamage() { return damage; }

	public boolean isOffScreen() {
        if (hitbox.x >= 960)
        {
        	return true;
        }
        return false;
    }
}
