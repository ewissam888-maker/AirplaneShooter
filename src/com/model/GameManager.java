package com.model;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.math.Rectangle;
import com.model.GameData.LevelConfig;

public class GameManager {

    private final Player player;
    private final ArrayList<Tir> tirs = new ArrayList<>();
    private final ArrayList<Enemy> enemies = new ArrayList<>();
    private final ArrayList<Tir> bossTirs = new ArrayList<>();

    private final List<LevelConfig> levels;
    private int currentLevelIndex = 0;
    private String currentBackground = "background.jpg";
    private GameState currentState = GameState.PLAYING;
    private final LevelStats levelStats = new LevelStats();

    public GameManager(GameData data) {
        this.levels = data.levels;
        this.player = new Player(60, 280, data.playerSpeed, data.playerHp);
        System.out.println("Vitesse joueur : " + data.playerSpeed);
        startLevel(0);
    }

    public void startLevel(int index) {
        this.currentLevelIndex = index;
        LevelConfig currentConfig = levels.get(index);
        levelStats.resetForLevel(currentConfig.id, levels.size());
        this.enemies.clear();
        this.enemies.addAll(LevelLoader.load(currentConfig.mapFile));
        this.currentBackground = LevelLoader.loadBackground(currentConfig.mapFile);
        this.tirs.clear();
        this.bossTirs.clear();
        this.currentState = GameState.PLAYING;
    }

    public void shoot() {
        if (currentState != GameState.PLAYING || isGameOver() || tirs.size() >= 3) return;
        Rectangle p = player.getHitbox();
        tirs.add(new Tir(p.x + p.width, p.y + p.height / 2));
    }

    public void update(float dt) {
        if (currentState != GameState.PLAYING) return;

        player.update(dt);
        for (Tir t : tirs) {
            t.update(dt);
        }
        for (Enemy e : enemies) {
            e.update(dt);
            if (e.readyToShoot(dt)) bossShoot(e);
        }
        for (Tir t : bossTirs) t.update(dt);
        bossTirs.removeIf(t -> bossTirHitsPlayer(t) || t.isOffScreen());

        enemies.removeIf(e -> {
            if (hitsEnemy(e)) {
                levelStats.recordEnemyDestroyed();
                return true;
            }
            return false;
        });
        enemies.removeIf(e -> hitsPlayer(e));
        enemies.removeIf(e -> {
            if (e.isOffScreen()) {
                levelStats.recordEnemyMissed();
                return true;
            }
            return false;
        });
        tirs.removeIf(t -> t.isOffScreen());

        LevelConfig currentConfig = getCurrentLevelConfig();
        if (isGameOver() || levelStats.getEnemiesMissed() >= currentConfig.maxEnemiesMissed) {
            currentState = GameState.GAME_OVER;
        } else if (enemies.isEmpty()) {
            currentState = GameState.LEVEL_TRANSITION;
        }
    }
    
    private void bossShoot(Enemy boss) {
        Rectangle b = boss.getHitbox();
        bossTirs.add(new Tir(b.x, b.y + b.height / 2, -400, 20));
    }

    private boolean bossTirHitsPlayer(Tir t) {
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
        if (player.getHitbox().overlaps(e.getHitbox())) {
            int hpBefore = player.getHp();
            player.takeDamage(e.getIsBoss() ? 40 : 20);
            levelStats.recordHpLost(hpBefore - player.getHp());
            return !e.getIsBoss();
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

    public String getCurrentBackground() { return currentBackground; }
    public GameState getCurrentState() { return currentState; }
    public LevelStats getLevelStats() { return levelStats; }
    public ArrayList<Tir> getBossTirs() { return bossTirs; }
    public Player getPlayer() { return player; }
    public ArrayList<Tir> getTirs() { return tirs; }
    public ArrayList<Enemy> getEnemies() { return enemies; }
    public boolean isGameOver() { return player.getHp() <= 0; }
}