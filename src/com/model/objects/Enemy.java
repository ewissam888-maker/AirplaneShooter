package com.model.objects;

import com.model.movement.MovementStrategy;

public class Enemy extends GameObject {

    private final float speed;
    private final MovementStrategy movement;
    private final String skin;
    private final boolean isBoss;
    private int hp;
    private static final float SHOOT_DELAY = 1.5f; // secondes entre deux tirs
    private float shootTimer;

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
        System.out.println("Vie : " + hp);
        return hp <= 0;
    }

    @Override
    public void update(float dt) {
        movement.move(hitbox, speed, dt);
       
    }
    
    // Renvoie true quand le boss doit tirer.
    public boolean readyToShoot(float dt) {
        
        if (!isBoss || hitbox.x + hitbox.width > 960) return false;
        shootTimer += dt;
        if (shootTimer < SHOOT_DELAY) return false;
        shootTimer = 0;
        return true;
    }

    public boolean isOffScreen() {
        return hitbox.x + hitbox.width < 0;
    }

    public String getSkin() { return skin; }
    
    
    public boolean getIsBoss() { return isBoss ; }
}