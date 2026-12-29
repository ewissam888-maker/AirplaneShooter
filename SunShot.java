package com.model.shoot;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.math.Rectangle;
import com.model.objects.Tir;

// des tirs en éventail depuis le centre
public class SunShot implements ShootStrategy {
    private static final int RAYS = 9;
    private static final float MAX_ANGLE = 80; // degrés de part et d'autre de l'horizontale

    @Override
    public List<Tir> shoot(Rectangle shooter, float speed, int damage) {
        float x = shooter.x + shooter.width / 2;
        float y = shooter.y + shooter.height / 2;
        List<Tir> tirs = new ArrayList<>();
        for (int i = 0; i < RAYS; i++) {
            double angle = Math.toRadians(-MAX_ANGLE + i * 2 * MAX_ANGLE / (RAYS - 1));
            float speedX = speed * (float) Math.cos(angle); // même sens que speed
            float speedY = Math.abs(speed) * (float) Math.sin(angle);
            tirs.add(new Tir(x, y, speedX, speedY, damage));
        }
        return tirs;
    }
    @Override
    public ShootStrategy copy() { return new SunShot(); }
}