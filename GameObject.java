package com.model.objects;

import com.badlogic.gdx.math.Rectangle;

public abstract class GameObject {
	protected final Rectangle hitbox;
	
	protected GameObject(float x, float y, float width, float height) {
	    hitbox = new Rectangle(x, y, width, height);
	    
	}
	
	public abstract void update(float dt);
	
	
	public Rectangle getHitbox() {
	    return hitbox;
	}
}
