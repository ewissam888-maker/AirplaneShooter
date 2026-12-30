
package com.model.movement;

import com.badlogic.gdx.math.Rectangle;


// Mouvement vertical (uniquement Boss)
public class VerticalMovement implements MovementStrategy {
	
	private float direction = -1;
	
    @Override
    public void move(Rectangle hitbox, float speed, float dt) {
    	if (hitbox.x + hitbox.width > 940) {               // d'abord, entrer dans l'écran
            hitbox.x -= speed * dt;
            return;
        }
        hitbox.y += direction * speed * dt;
        if (hitbox.y <= 0) {                        // bord bas atteint
            hitbox.y = 0;                           // on le replace au bord
            direction = 1;                          // il repart vers le haut
        }
        if (hitbox.y + hitbox.height >= 550) {      // son sommet touche le bandeau
            hitbox.y = 550 - hitbox.height;         // on le replace juste dessous
            direction = -1;                         // il repart vers le bas
        }
    }
    @Override
    public MovementStrategy copy() { return new VerticalMovement(); }
}