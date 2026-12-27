package com.model.bonuses;

import com.model.objects.Player;

/** Rend des points de vie, sans dépasser le maximum. */
public class HealEffect implements BonusEffect {
    private final float amount;

    public HealEffect(float amount) { this.amount = amount; }

    @Override
    public void apply(Player player) { player.heal((int) amount); }

    @Override
    public BonusEffect copy(float value) { return new HealEffect(value); }

    @Override
    public float defaultValue() { return 20; }

    @Override
    public String defaultSkin() { return "health.png"; }
}
