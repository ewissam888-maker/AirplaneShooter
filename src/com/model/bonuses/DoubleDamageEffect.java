package com.model.bonuses;

import com.model.objects.Player;

/** Double les dégâts des tirs pendant quelques secondes. */
public class DoubleDamageEffect implements BonusEffect {
    private final float duration;

    public DoubleDamageEffect(float duration) { this.duration = duration; }

    @Override
    public void apply(Player player) { player.activateDoubleDamage(duration); }

    @Override
    public BonusEffect copy(float value) { return new DoubleDamageEffect(value); }

    @Override
    public float defaultValue() { return 5; }

    @Override
    public String defaultSkin() { return "double_damage.png"; }
}
