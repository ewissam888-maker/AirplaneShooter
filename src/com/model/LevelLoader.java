package com.model;

import java.util.ArrayList;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Rectangle;

public class LevelLoader {

    private static final MovementFactory FACTORY = new MovementFactory();

    static {
        FACTORY.register("straight", new StraightMovement());
        FACTORY.register("sine", new SineMovement());
        FACTORY.register("charge", new ChargeMovement());
        FACTORY.register("boss", new VerticalMovement());
    }

    public static String loadBackground(String path){
        TiledMap map = new TmxMapLoader().load(path);
        String name = map.getProperties().get("map","background.jpg", String.class);
        map.dispose();
        return name;
    }

    public static ArrayList<Enemy> load(String path) {
        TiledMap map = new TmxMapLoader().load(path);
        ArrayList<Enemy> enemies = new ArrayList<>();
        for (MapObject o : map.getLayers().get("enemies").getObjects()) {
            Rectangle r = ((RectangleMapObject) o).getRectangle();
            float speed = o.getProperties().get("speed", 200f, Float.class);
            String strategy = o.getProperties().get("Strategy", "straight", String.class);
            boolean isBoss = strategy.equalsIgnoreCase("boss"); // propre à chaque ennemi
            String skin = o.getProperties().get("Skin", "enemy.png", String.class);
            int hp = o.getProperties().get("hp", 10, Integer.class);
            
            enemies.add(new Enemy(r.x, r.y, speed, FACTORY.build(strategy),skin, isBoss,hp));
        }

        map.dispose();
        return enemies;
    }
}