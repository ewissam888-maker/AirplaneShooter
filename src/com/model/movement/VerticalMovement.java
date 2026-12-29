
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
        if (hitbox.y <= 0) direction = 1;                    // rebond en bas
        if (hitbox.y + hitbox.height >= 560) direction = -1; // rebond en haut
    }
    @Override
    public MovementStrategy copy() { return new VerticalMovement(); }
}