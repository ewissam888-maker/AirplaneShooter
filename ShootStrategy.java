package com.model.shoot;

import java.util.List;

import com.badlogic.gdx.math.Rectangle;
import com.model.objects.Tir;

public interface ShootStrategy {
    
    List<Tir> shoot(Rectangle shooter, float speed, int damage);
    
    ShootStrategy copy();

    //Place le tir sur le Bord du tireur d'où partent les tirs. (Joueur ou ennemis)
    static float departX(Rectangle shooter, float speed) {
        return speed > 0 ? shooter.x + shooter.width : shooter.x;
    }
}