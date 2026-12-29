package com.model.objects;

public class Explosion extends GameObject {

    private static final float DURATION = 0.4f;

    private float time;

    public Explosion(GameObject source) {
        super(source.getHitbox().x, source.getHitbox().y,
                source.getHitbox().width, source.getHitbox().height);
    }

    @Override
    public void update(float dt) { time += dt; }

    public boolean isFinished() { return time >= DURATION; }

    public float getRadius() {
        return hitbox.width / 2 * Math.min(1, time / DURATION);
    }
}
