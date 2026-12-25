package com.model;

public class Enemy extends GameObject {

    private final float speed;
    private final MovementStrategy movement;
    private final String skin;
    private final boolean isBoss;
    private int hp;

    public Enemy(float x, float y, float speed, MovementStrategy movement, String skin, boolean isBoss,int hp) {
    	super(x, y, isBoss ? 48 * 2 : 48, isBoss ? 32 * 2 : 32); // Augmenter la taille si c'est un boss
        this.speed = speed;
        this.movement = movement;
        this.skin = skin;
        this.isBoss = isBoss;
        this.hp = hp;
    }

    /** Renvoie true si l'ennemi est détruit. */
    public boolean takeDamage(int damage) {
        hp -= damage;
        return hp <= 0;
    }

    @Override
    public void update(float dt) {
        movement.move(hitbox, speed, dt);
       
    }

    public boolean isOffScreen() {
        return hitbox.x + hitbox.width < 0;
    }

    public String getSkin() { return skin; }
    
    
    public boolean getIsBoss() { return isBoss ; }
}