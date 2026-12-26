package com.model;

import java.util.ArrayList;
import com.badlogic.gdx.math.Rectangle;

public class GameManager {

    private final Player player;
    private final ArrayList<Tir> tirs = new ArrayList<>();
    private final ArrayList<Enemy> enemies;


    public GameManager(ArrayList<Enemy> enemies, int playerHp, int playerSpeed) {
        this.enemies = enemies;
        this.player = new Player(60, 280, playerSpeed, playerHp);
        System.out.println("Vitesse joueur : " + playerSpeed);
    }

    public void shoot() {
        if (isGameOver() || tirs.size() >= 3) return;
        Rectangle p = player.getHitbox();
        tirs.add(new Tir(p.x + p.width, p.y + p.height / 2));
    }

    public void update(float dt) {
        if (isGameOver()) return;


        player.update(dt);
        for (Tir t : tirs) {
            t.update(dt);
        }
        for (Enemy e : enemies) e.update(dt);
        enemies.removeIf(e -> hitsEnemy(e));
        enemies.removeIf(e -> hitsPlayer(e));
        enemies.removeIf(e -> e.isOffScreen());
        tirs.removeIf(t -> t.isOffScreen());
    }


    private boolean hitsEnemy(Enemy e) {
        for (Tir t : tirs) {
            if (t.getHitbox().overlaps(e.getHitbox())) {
                tirs.remove(t);                      // le tir disparaît toujours
                return e.takeDamage(t.getDamage());  // true si l'ennemi est détruit
            }
        }
        return false;
    }

    private boolean hitsPlayer(Enemy e) {
        if (player.getHitbox().overlaps(e.getHitbox())) {
            player.takeDamage(e.getIsBoss() ? 40 : 20);
            return !e.getIsBoss();   // le boss reste après le choc
        }
        return false;
    }

    public Player getPlayer() {
        return player;
    }



    public ArrayList<Tir> getTirs() {
        return tirs;
    }

    public ArrayList<Enemy> getEnemies() { return enemies; }
    public boolean isGameOver() { return player.getHp() <= 0; }
}