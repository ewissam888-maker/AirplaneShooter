package com.model;

import java.util.ArrayList;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Rectangle;



public class LevelLoader {

    public static ArrayList<Enemy> load(String path) {
        TiledMap map = new TmxMapLoader().load(path);
        ArrayList<Enemy> enemies = new ArrayList<>();

        for (MapObject o : map.getLayers().get("enemies").getObjects()) {
            Rectangle r = ((RectangleMapObject) o).getRectangle();
            float speed = o.getProperties().get("speed", 200f, Float.class);
            enemies.add(new Enemy(r.x, r.y, speed, new SineMovement()));
        }

        map.dispose();
        return enemies;
    }
}