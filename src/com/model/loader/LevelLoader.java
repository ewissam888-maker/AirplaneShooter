package com.model.loader;

import java.util.ArrayList;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Rectangle;
import com.model.bonuses.BonusEffect;
import com.model.bonuses.BonusFactory;
import com.model.bonuses.DoubleDamageEffect;
import com.model.bonuses.DoubleShotEffect;
import com.model.bonuses.HealEffect;
import com.model.movement.ChargeMovement;
import com.model.movement.MovementFactory;
import com.model.movement.SineMovement;
import com.model.movement.StraightMovement;
import com.model.movement.VerticalMovement;
import com.model.objects.Bonus;
import com.model.objects.Enemy;

public class LevelLoader {

    private static final MovementFactory FACTORY = new MovementFactory();

    private static final BonusFactory BONUS_FACTORY = new BonusFactory();

    static {
        BONUS_FACTORY.register("health", new HealEffect(20));
        BONUS_FACTORY.register("doubleShot", new DoubleShotEffect(5));
        BONUS_FACTORY.register("doubleDamage", new DoubleDamageEffect(5));
        FACTORY.register("straight", new StraightMovement());
        FACTORY.register("sine", new SineMovement());
        FACTORY.register("charge", new ChargeMovement());
        FACTORY.Bossregister("vertically", new VerticalMovement());
    }

    public static String loadBackground(String path){
        TiledMap map = new TmxMapLoader().load(path);
        String name = map.getProperties().get("map", "space_animated", String.class);        map.dispose();
        return name;
    }

    /**
     * Lit la couche d'objets "bonuses" (facultative).
     * Propriétés : Bonus (health ou doubleShot), value, speed, Skin.
     */
    public static ArrayList<Bonus> loadBonuses(String path) {
        TiledMap map = new TmxMapLoader().load(path);
        ArrayList<Bonus> bonuses = new ArrayList<>();
        MapLayer layer = map.getLayers().get("bonuses");

        if (layer != null) {
            for (MapObject o : layer.getObjects()) {
                Rectangle r = ((RectangleMapObject) o).getRectangle();
                String type = o.getProperties().get("Bonus", "health", String.class);
                Float speed = readFloat(o, "speed");
                BonusEffect effect = BONUS_FACTORY.build(type, readFloat(o, "value"));
                String skin = o.getProperties().get("Skin", effect.defaultSkin(), String.class);
                bonuses.add(new Bonus(r.x, r.y, speed != null ? speed : 150, effect, skin));
            }
        }

        map.dispose();
        return bonuses;
    }

    /** Nombre écrit dans Tiled (int, float ou texte), ou null s'il est absent. */
    private static Float readFloat(MapObject o, String name) {
        Object value = o.getProperties().get(name);
        return value == null ? null : Float.valueOf(value.toString());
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