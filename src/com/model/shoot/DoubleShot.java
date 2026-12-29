package com.model.shoot;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.math.Rectangle;
import com.model.objects.Tir;

/** Deux tirs côte à côte. */
public class DoubleShot implements ShootStrategy {
    @Override
    public List<Tir> shoot(Rectangle shooter, float speed, int damage) {
        float x = ShootStrategy.departX(shooter, speed);
        float middle = shooter.y + shooter.height / 2;
        List<Tir> tirs = new ArrayList<>();
        tirs.add(new Tir(x, middle - 10, speed, damage));
        tirs.add(new Tir(x, middle + 10, speed, damage));
        return tirs;
    }
    @Override
    public ShootStrategy copy() { return new DoubleShot(); }
}