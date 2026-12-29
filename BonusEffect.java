package com.model.bonuses;

import com.model.objects.Player;


public interface BonusEffect {
    // Applique l'effet au joueur qui ramasse le bonus.
    void apply(Player player);

    
    BonusEffect copy(float value);

    // Valeur utilisée si Tiled n'en précise pas. 
    float defaultValue();

    // Image utilisée si Tiled ne précise pas de Skin.
    String defaultSkin();
}
