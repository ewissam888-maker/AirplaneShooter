package com.model.objects;

import java.util.List;

import com.model.movement.MovementStrategy;

public class Boss extends Enemy {

    private static final float ANGRY_SHOOT_DELAY = 1.1f;

    public Boss(float x, float y, float width, float height, float speed,
                MovementStrategy movement, String skin, int hp) {
        super(x, y, width, height, speed, movement, skin, true, hp);
    }

    public boolean isAngry() {
        return getHp() <= getMaxHp() / 2;
    }

    @Override
    protected float getShootDelay() {
        return isAngry() ? ANGRY_SHOOT_DELAY : super.getShootDelay();
    }

    @Override
    public List<Tir> createTirs() {
        List<Tir> tirs = super.createTirs();
        tirs.add(createTir(hitbox.y));
        tirs.add(createTir(hitbox.y + hitbox.height));
        return tirs;
    }

    @Override
    public int getContactDamage() { return 40; }

    @Override
    public boolean diesOnContact() { return false; }

    @Override
    public boolean hasHealthBar() { return true; }

    @Override
    public int getPoints() { return 200; }
}
