package com.model;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.math.Rectangle;
import com.model.loader.GameData;
import com.model.loader.LevelLoader;
import com.model.loader.LevelStats;
import com.model.loader.GameData.LevelConfig;
import com.model.objects.Bonus;
import com.model.objects.Enemy;
import com.model.objects.Explosion;
import com.model.objects.Player;
import com.model.objects.Tir;
import com.model.shoot.*;

public class GameManager {

    private static final int MAX_TIRS = 5;

    private final Player player;
    private final ArrayList<Tir> tirs = new ArrayList<>();
    private final ArrayList<Enemy> enemies = new ArrayList<>();
    private final ArrayList<Tir> enemyTirs = new ArrayList<>();
    private final ArrayList<Bonus> bonuses = new ArrayList<>();
    private final ArrayList<Explosion> explosions = new ArrayList<>();

    private final List<LevelConfig> levels;
    private int currentLevelIndex = 0;
    private GameState currentState = GameState.PLAYING;
    private final LevelStats levelStats = new LevelStats();
    private int score = 0;

    public GameManager(GameData data) {
        this.levels = data.levels;
        this.player = new Player(60, 280, data.playerSpeed, data.playerHp);
        startLevel(0);
    }

    public void startLevel(int index) {
        this.currentLevelIndex = index;
        LevelConfig currentConfig = levels.get(index);
        levelStats.resetForLevel(currentConfig.id, levels.size());
        this.enemies.clear();
        this.enemies.addAll(LevelLoader.load(currentConfig.mapFile));
        this.tirs.clear();
        this.enemyTirs.clear();
        this.explosions.clear();
        this.bonuses.clear();
        this.bonuses.addAll(LevelLoader.loadBonuses(currentConfig.mapFile));
        this.player.clearBonuses();
        this.currentState = GameState.PLAYING;
    }

    // Tire un projectile, ou deux côte à côte avec le bonus.
    public void shoot() {
        int maxTirs = player.hasDoubleShot() ? MAX_TIRS * 2 : MAX_TIRS;
        if (currentState != GameState.PLAYING || isGameOver() || tirs.size() >= maxTirs) return;
        Rectangle p = player.getHitbox();
        float x = p.x + p.width;
        float middle = p.y + p.height / 2;
        ShootStrategy s = player.hasDoubleShot() ? new DoubleShot() : new SingleShot();
        tirs.addAll(s.shoot(p, Tir.getBaseSpeed(), Tir.getBaseDamage() * player.getDamageMultiplier()));
    }

    // Crée un tir du joueur, avec les dégâts du moment. 
    private Tir createTir(float x, float y) {
        return new Tir(x, y, Tir.getBaseSpeed(), Tir.getBaseDamage() * player.getDamageMultiplier());
    }

    public void update(float dt) {
        if (currentState != GameState.PLAYING) return;

        player.update(dt);
        updateBonuses(dt);
        for (Tir t : tirs) {
            t.update(dt);
        }
        for (Enemy e : enemies) {
            e.update(dt);
            if (e.readyToShoot(dt)) enemyTirs.addAll(e.createTirs());
        }
        for (Tir t : enemyTirs) t.update(dt);
        enemyTirs.removeIf(t -> enemyTirHitsPlayer(t) || t.isOffScreen());

        enemies.removeIf(e -> {
            if (hitsEnemy(e)) {
                levelStats.recordEnemyDestroyed();
                score += e.getPoints();
                explosions.add(new Explosion(e));
                return true;
            }
            return false;
        });
        enemies.removeIf(e -> hitsPlayer(e));
        for (Enemy e : enemies) {
            if (e.isOffScreen()) {
                levelStats.recordEnemyMissed();
                e.comeBack();
            }
        }
        tirs.removeIf(t -> t.isOffScreen());
        for (Explosion x : explosions) x.update(dt);
        explosions.removeIf(x -> x.isFinished());
        if (enemies.isEmpty()) enemyTirs.clear();

        if (isGameOver()) {
            currentState = GameState.GAME_OVER;
        } else if (enemies.isEmpty() && explosions.isEmpty()) {
            currentState = GameState.LEVEL_TRANSITION;
        }
    }

    // Déplace les bonus et applique ceux que le joueur touche.
    private void updateBonuses(float dt) {
        for (Bonus b : bonuses) b.update(dt);
        bonuses.removeIf(b -> {
            if (player.getHitbox().overlaps(b.getHitbox())) {
                b.applyTo(player);
                return true;
            }
            return b.isOffScreen();
        });
    }

    private boolean enemyTirHitsPlayer(Tir t) {
        if (!player.getHitbox().overlaps(t.getHitbox())) return false;
        int hpBefore = player.getHp();
        player.takeDamage(t.getDamage());
        levelStats.recordHpLost(hpBefore - player.getHp());
        return true;
    }

    public void confirmTransition() {
        if (currentState != GameState.LEVEL_TRANSITION) return;

        if (hasNextLevel()) {
            startLevel(currentLevelIndex + 1);
        } else {
            currentState = GameState.VICTORY;
        }
    }

    private boolean hitsEnemy(Enemy e) {
        for (Tir t : tirs) {
            if (t.getHitbox().overlaps(e.getHitbox())) {
                tirs.remove(t);
                return e.takeDamage(t.getDamage());
            }
        }
        return false;
    }

    private boolean hitsPlayer(Enemy e) {
    	if (player.getInvincibleTime() > 0) return false;
        if (player.getHitbox().overlaps(e.getHitbox())) {
            int hpBefore = player.getHp();
            player.takeDamage(e.getContactDamage());
            levelStats.recordHpLost(hpBefore - player.getHp());
            if (e.diesOnContact()) {
                explosions.add(new Explosion(e));
                levelStats.recordEnemyDestroyed();
            }
            return e.diesOnContact();
        }
        return false;
    }

    public LevelConfig getCurrentLevelConfig() {
        return levels.get(currentLevelIndex);
    }

    public boolean hasNextLevel() {
        return currentLevelIndex + 1 < levels.size();
    }

    public String getNextLevelName() {
        if (hasNextLevel()) {
            return levels.get(currentLevelIndex + 1).name;
        }
        return "Fin de la mission";
    }

    public GameState getCurrentState() { return currentState; }
    public LevelStats getLevelStats() { return levelStats; }
    public int getScore() { return score; }
    public ArrayList<Explosion> getExplosions() { return explosions; }
    public ArrayList<Tir> getEnemyTirs() { return enemyTirs; }
    public Player getPlayer() { return player; }
    public ArrayList<Bonus> getBonuses() { return bonuses; }
    public ArrayList<Tir> getTirs() { return tirs; }
    public ArrayList<Enemy> getEnemies() { return enemies; }
    public boolean isGameOver() { return player.getHp() <= 0; }
}