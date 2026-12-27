package com.model.bonuses;

import com.model.objects.Player;

/**
 * Effet d'un bonus sur le joueur (pattern Strategy).
 * Chaque effet sert aussi de prototype à la BonusFactory.
 */
public interface BonusEffect {
    /** Applique l'effet au joueur qui ramasse le bonus. */
    void apply(Player player);

    /** Nouvel effet du même type, avec la valeur choisie (Prototype). */
    BonusEffect copy(float value);

    /** Valeur utilisée si Tiled n'en précise pas. */
    float defaultValue();

    /** Image utilisée si Tiled ne précise pas de Skin. */
    String defaultSkin();
}
