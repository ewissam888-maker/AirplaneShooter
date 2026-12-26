package com.view;

import java.util.HashMap;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;

import com.model.Enemy;
import com.model.GameData.LevelConfig;
import com.model.GameManager;
import com.model.GameState;
import com.model.LevelStats;
import com.model.Tir;

public class GameRenderer {

    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();
    private String background = "background.jpg";

    private final Map<String, Texture> textures = new HashMap<>();

    private final MenuRenderer menu = new MenuRenderer();

    private GameManager shownGame;
    private float shownHp;

    public void setBackground(String name) {
        background = name;
    }

    public void render(GameManager GM) {

        if (GM.getCurrentState() == GameState.LEVEL_TRANSITION
                || GM.getCurrentState() == GameState.VICTORY
                || GM.getCurrentState() == GameState.GAME_OVER) {
            renderTransition(GM);
            return;
        }

        ScreenUtils.clear(0, 0, 0.2f, 1);

        batch.begin();
        draw(background, new Rectangle(0, 0, 960, 600));
        draw("player.png", GM.getPlayer().getHitbox());

        for (Enemy e : GM.getEnemies()) {
            draw(e.getSkin(), e.getHitbox());
        }

        batch.end();

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        shapes.setColor(Color.YELLOW);

        for (Tir t : GM.getTirs()) {
            Rectangle r = t.getHitbox();
            shapes.rect(r.x, r.y, r.width, r.height);
        }

        drawHealthBar(GM);

        shapes.end();
    }

    private void drawHealthBar(GameManager GM) {
        int hp = GM.getPlayer().getHp();
        int maxHp = GM.getPlayer().getMaxHp();

        if (GM != shownGame) {
            shownGame = GM;
            shownHp = hp;
        }
        shownHp = Math.max(hp, shownHp - 40 * Gdx.graphics.getDeltaTime());

        float ratio = shownHp / maxHp;
        shapes.setColor(Color.DARK_GRAY);
        shapes.rect(10, 570, 200, 18);
        shapes.setColor(ratio > 0.3f ? Color.GREEN : Color.RED);
        shapes.rect(10, 570, 200 * ratio, 18);
    }

    private void renderTransition(GameManager GM) {

        boolean isGameOver = GM.getCurrentState() == GameState.GAME_OVER;

        if (isGameOver) {
            ScreenUtils.clear(0.2f, 0.05f, 0.05f, 1);
        } else {
            ScreenUtils.clear(0, 0, 0.15f, 1);
        }

        LevelConfig config = GM.getCurrentLevelConfig();
        LevelStats stats = GM.getLevelStats();
        float width = Gdx.graphics.getWidth();
        float y = 480f;
        float spacing = 38f;

        batch.begin();

        font.getData().setScale(2f);
        if (isGameOver) {
            font.setColor(Color.SALMON);
            font.draw(batch, config.gameOverTitle, 0, y, width, Align.center, false);
        } else {
            font.setColor(Color.WHITE);
            font.draw(batch, config.transitionTitle, 0, y, width, Align.center, false);
        }
        y -= spacing * 1.3f;

        font.setColor(Color.WHITE);
        font.getData().setScale(1.3f);
        font.draw(
            batch,
            "Progression : Niveau " + stats.getCurrentLevelNumber() + " / " + stats.getTotalLevels(),
            0,
            y,
            width,
            Align.center,
            false
        );
        y -= spacing * 1.5f;

        for (String key : config.displayedStats) {
            String line = formatStatLine(key, stats, config);
            if (line != null) {
                font.draw(batch, line, 0, y, width, Align.center, false);
                y -= spacing;
            }
        }

        y -= spacing * 0.6f;

        if (!isGameOver) {
            if (GM.hasNextLevel()) {
                font.setColor(Color.CYAN);
                font.draw(batch, "Niveau suivant : " + GM.getNextLevelName(), 0, y, width, Align.center, false);
            } else {
                font.setColor(Color.GOLD);
                font.draw(batch, "Tous les niveaux sont terminés !", 0, y, width, Align.center, false);
            }
            y -= spacing * 1.5f;
        }

        font.setColor(Color.LIGHT_GRAY);
        String prompt = (!isGameOver && GM.hasNextLevel())
                ? "Appuyez sur ENTRÉE pour continuer..."
                : "Appuyez sur ENTRÉE pour revenir au menu...";
        font.draw(batch, prompt, 0, y, width, Align.center, false);

        font.getData().setScale(1f);
        batch.end();
    }

    private String formatStatLine(String key, LevelStats stats, LevelConfig config) {
        switch (key) {
            case "hpLost":
            case "livesLost":
                return "Points de vie perdus : " + stats.getHpLost();
            case "enemiesMissed":
                return "Vaisseaux ennemis ratés : " + stats.getEnemiesMissed() + " / " + config.maxEnemiesMissed;
            case "enemiesDestroyed":
                return "Vaisseaux ennemis détruits : " + stats.getEnemiesDestroyed();
            default:
                return null;
        }
    }

    public void renderMenu() {
        menu.render();
    }

    public boolean isPlayButtonClicked() {
        return menu.isStartClicked();
    }

    private void draw(String skin, Rectangle r) {

        if (skin == null || !Gdx.files.internal("assets/images/" + skin).exists()) {
            return;
        }

        Texture texture = textures.computeIfAbsent(
                skin,
                name -> new Texture(
                        Gdx.files.internal("assets/images/" + name)
                )
        );

        batch.draw(texture, r.x, r.y, r.width, r.height);
    }

    public void dispose() {
        menu.dispose();

        shapes.dispose();
        batch.dispose();
        font.dispose();

        for (Texture t : textures.values()) {
            t.dispose();
        }
    }
}