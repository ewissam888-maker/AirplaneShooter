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
import com.model.movement.MovementStrategy;
import com.model.movement.SineMovement;
import com.model.movement.StraightMovement;
import com.model.movement.VerticalMovement;
import com.model.objects.Bonus;
import com.model.objects.Boss;
import com.model.objects.Enemy;
import com.model.shoot.*;

public class LevelLoader {

    private static final MovementFactory FACTORY = new MovementFactory();

    private static final BonusFactory BONUS_FACTORY = new BonusFactory();
    
    private static final ShootFactory SHOOT_FACTORY = new ShootFactory();

    
    // Enregistre Chaque Objet dans son dico
    static {
    	SHOOT_FACTORY.register("single", new SingleShot());
        SHOOT_FACTORY.register("double", new DoubleShot());
        SHOOT_FACTORY.register("sun", new SunShot());
        BONUS_FACTORY.register("health", new HealEffect(20));
        BONUS_FACTORY.register("doubleShot", new DoubleShotEffect(5));
        BONUS_FACTORY.register("doubleDamage", new DoubleDamageEffect(5));
        FACTORY.register("straight", new StraightMovement());
        FACTORY.register("sine", new SineMovement());
        FACTORY.register("charge", new ChargeMovement());
        FACTORY.registerBoss("vertically", new VerticalMovement());
    }

    /**
     * Lit la couche d'objets "bonuses".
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
        for (MapObject o : map.getLayers().get("enemies").getObjects()) {
        	
            Rectangle r = ((RectangleMapObject) o).getRectangle();
            
            Float speedValue = readFloat(o, "speed");
            float speed = speedValue != null ? speedValue : 200;
            
            // Mouvement de l'ennemi. Par defaut straight
            String strategy = o.getProperties().get("Strategy", "straight", String.class);
            // Skin de l'ennemi. Par defaut enemy.png
            String skin = o.getProperties().get("Skin", "enemy.png", String.class);
            
            // Nb Hp de l'ennemi. Par defaut 10
            int hp = o.getProperties().get("hp", 10, Integer.class);

             
            boolean isBoss = o.getProperties().get("boss", false, boolean.class);
            // Capacite de tirer. Par defaut false
            boolean canShoot = o.getProperties().get("shoots", false, boolean.class);
            int damage = (canShoot || isBoss) ? o.getProperties().get("damage", 10, Integer.class) : 0;
            
            // Mouvement du boss. Par defaut vertically
            String bossStrategy = o.getProperties().get("BossStrategy", "vertically", String.class);


            String chosenStrategy = isBoss ? bossStrategy : strategy;

            MovementStrategy movement = FACTORY.build(chosenStrategy, isBoss);
            
            
            String shot = o.getProperties().get("Shot", isBoss ? "sun" : "single", String.class);
            ShootStrategy shooting = SHOOT_FACTORY.build(shot);
            
            if (isBoss) {
                enemies.add(new Boss(r.x, r.y, r.width, r.height, speed, movement, shooting,skin, hp, damage));
            } else {
                enemies.add(new Enemy(r.x, r.y, r.width, r.height, speed, movement, shooting,skin, canShoot, hp, damage));
            }
        }

        map.dispose();
        return enemies;
    }
}