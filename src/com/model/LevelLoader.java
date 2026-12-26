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
        FACTORY.Bossregister("vertically", new VerticalMovement());
    }

    public static String loadBackground(String path){
        TiledMap map = new TmxMapLoader().load(path);
        String name = map.getProperties().get("map","background_espace.jpg", String.class);
        map.dispose();
        return name;
    }

    public static ArrayList<Enemy> load(String path) {
        TiledMap map = new TmxMapLoader().load(path);
        ArrayList<Enemy> enemies = new ArrayList<>();
        map.getProperties().get("map","background.png", String.class);
        for (MapObject o : map.getLayers().get("enemies").getObjects()) {
            Rectangle r = ((RectangleMapObject) o).getRectangle();
            float speed = o.getProperties().get("speed", 200f, Float.class);
            String strategy = o.getProperties().get("Strategy", "straight", String.class);
            String skin = o.getProperties().get("Skin", "enemy.png", String.class);
            int hp = o.getProperties().get("hp", 10, Integer.class);
            
            // Verifier si l'ennemi est un boss 
            boolean isBoss = o.getProperties().get("boss", false, boolean.class);
            String BossStrategy = o.getProperties().get("BossStrategy", "vertically", String.class);
            
 
            String chosenStrategy = isBoss ? BossStrategy : strategy;
            
            enemies.add(new Enemy(r.x, r.y, speed, FACTORY.build(chosenStrategy, isBoss),skin, isBoss,hp));
        }

        map.dispose();
        return enemies;
    }
}