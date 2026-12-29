package com.model.shoot;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.math.Rectangle;
import com.model.objects.Tir;

/** Un tir au milieu. */
public class SingleShot implements ShootStrategy {
    @Override
    public List<Tir> shoot(Rectangle shooter, float speed, int damage) {
        float x = ShootStrategy.departX(shooter, speed);
        float middle = shooter.y + shooter.height / 2;
        List<Tir> tirs = new ArrayList<>();
        tirs.add(new Tir(x, middle, speed, damage));
        return tirs;
    }
    @Override
    public ShootStrategy copy() { return new SingleShot(); }
}