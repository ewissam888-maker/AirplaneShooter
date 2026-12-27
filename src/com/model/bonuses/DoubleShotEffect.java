package com.model.bonuses;

import com.model.objects.Player;

/** Double les tirs du joueur pendant quelques secondes. */
public class DoubleShotEffect implements BonusEffect {
    private final float duration;

    public DoubleShotEffect(float duration) { this.duration = duration; }

    @Override
    public void apply(Player player) { player.activateDoubleShot(duration); }

    @Override
    public BonusEffect copy(float value) { return new DoubleShotEffect(value); }

    @Override
    public float defaultValue() { return 5; }

    @Override
    public String defaultSkin() { return "double_shot.png"; }
}
