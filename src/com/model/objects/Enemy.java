package com.model.objects;

import java.util.ArrayList;
import java.util.List;

import com.model.movement.MovementStrategy;

public class Enemy extends GameObject {

    private static final float SHOOT_DELAY = 1.5f;
    private static final float TIR_SPEED = -400;
    private static final int TIR_DAMAGE = 15;
    private static final float COME_BACK_BOOST = 1.25f;
    private static final float MAX_SPEED = 450;

    private final float startY;
    private final String skin;
    private final boolean canShoot;
    private final int maxHp;
    private MovementStrategy movement;
    private float speed;
    private int hp;
    private float shootTimer;

    public Enemy(float x, float y, float width, float height, float speed,
                 MovementStrategy movement, String skin, boolean canShoot, int hp) {
        super(x, y, width, height);
        this.startY = y;
        this.speed = speed;
        this.movement = movement;
        this.skin = skin;
        this.canShoot = canShoot;
        this.maxHp = hp;
        this.hp = hp;
    }

    @Override
    public void update(float dt) {
        movement.move(hitbox, speed, dt);
    }

    public boolean takeDamage(int damage) {
        hp -= damage;
        return hp <= 0;
    }

    public void comeBack() {
        hitbox.setPosition(960, startY);
        movement = movement.copy();
        speed = Math.max(speed, Math.min(MAX_SPEED, speed * COME_BACK_BOOST));
    }

    public boolean readyToShoot(float dt) {
        if (!canShoot || hitbox.x + hitbox.width > 960) return false;
        shootTimer += dt;
        if (shootTimer < getShootDelay()) return false;
        shootTimer = 0;
        return true;
    }

    public List<Tir> createTirs() {
        List<Tir> tirs = new ArrayList<>();
        tirs.add(createTir(hitbox.y + hitbox.height / 2));
        return tirs;
    }

    protected Tir createTir(float y) {
        return new Tir(hitbox.x, y, TIR_SPEED, TIR_DAMAGE);
    }

    protected float getShootDelay() { return SHOOT_DELAY; }

    public boolean isOffScreen() {
        return hitbox.x + hitbox.width < 0;
    }

    public int getContactDamage() { return 20; }

    public boolean diesOnContact() { return true; }

    public boolean hasHealthBar() { return false; }

    public int getPoints() { return 10; }

    public String getSkin() { return skin; }

    public int getHp() { return hp; }

    public int getMaxHp() { return maxHp; }
}
