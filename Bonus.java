package com.model.objects;

import com.model.bonuses.BonusEffect;

/** Objet à ramasser, qui défile vers la gauche. */
public class Bonus extends GameObject {
    private static final float SIZE = 32;

    private final float speed;
    private final BonusEffect effect;
    private final String skin;

    public Bonus(float x, float y, float speed, BonusEffect effect, String skin) {
        super(x, y, SIZE, SIZE);
        this.speed = speed;
        this.effect = effect;
        this.skin = skin;
    }

    @Override
    public void update(float dt) { hitbox.x -= speed * dt; }

    public void applyTo(Player player) { effect.apply(player); }

    public boolean isOffScreen() { return hitbox.x + hitbox.width < 0; }

    public String getSkin() { return skin; }
}
