package com.model.objects;



import com.model.movement.MovementStrategy;
import com.model.shoot.ShootStrategy;

public class Boss extends Enemy {

    private static final float ANGRY_SHOOT_DELAY = 1.1f;

    public Boss(float x, float y, float width, float height, float speed,
            MovementStrategy movement, ShootStrategy shooting, String skin, int hp, int damage) {
    super(x, y, width, height, speed, movement, shooting, skin, true, hp, damage);
}

    public boolean isAngry() {
        return getHp() <= getMaxHp() / 2;
    }

    @Override
    protected float getShootDelay() {
        return isAngry() ? ANGRY_SHOOT_DELAY : super.getShootDelay();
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
