package com.view;

import java.util.HashMap;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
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

    private final Rectangle playButton = new Rectangle();
    private final Rectangle quitButton = new Rectangle();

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

        ScreenUtils.clear(0, 0, 0, 1);

        float width = Gdx.graphics.getWidth();
        float height = Gdx.graphics.getHeight();

        playButton.set(
                width / 2 - 120, height / 2 - 30, 240, 50
        );

        quitButton.set(
                width / 2 - 120, height / 2 - 100, 240, 50
        );

        float mouseX = Gdx.input.getX();
        float mouseY = height - Gdx.input.getY();

        batch.begin();

        draw("menu_background.png",
                new Rectangle(0, 0, width, height));

        batch.end();

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        if (playButton.contains(mouseX, mouseY)) {
            shapes.setColor(0.2f, 0.6f, 0.9f, 1);
        } else {
            shapes.setColor(0.1f, 0.4f, 0.7f, 1);
        }

        shapes.rect(
                playButton.x,
                playButton.y,
                playButton.width,
                playButton.height
        );

        if (quitButton.contains(mouseX, mouseY)) {
            shapes.setColor(0.7f, 0.2f, 0.2f, 1);
        } else {
            shapes.setColor(0.15f, 0.2f, 0.3f, 1);
        }

        shapes.rect(
                quitButton.x,
                quitButton.y,
                quitButton.width,
                quitButton.height
        );

        shapes.end();

        batch.begin();

        font.setColor(Color.WHITE);

        font.getData().setScale(3f);

        font.draw(
                batch,
                "AIRPLANE SHOOTER",
                0,
                height * 0.75f,
                width,
                Align.center,
                false
        );

        font.getData().setScale(1.7f);

        drawButtonText("JOUER", playButton);
        drawButtonText("QUITTER", quitButton);

        font.getData().setScale(1f);

        batch.end();
    }

    private void drawButtonText(String text, Rectangle button) {

        font.draw(
                batch,
                text,
                button.x,
                button.y + (button.height
                        + font.getCapHeight()) / 2,
                button.width,
                Align.center,
                false
        );
    }

    public boolean isPlayButtonClicked() {

        return Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)
                && playButton.contains(
                Gdx.input.getX(),
                Gdx.graphics.getHeight() - Gdx.input.getY()
        );
    }

    public boolean isQuitButtonClicked() {

        return Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)
                && quitButton.contains(
                Gdx.input.getX(),
                Gdx.graphics.getHeight() - Gdx.input.getY()
        );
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

        shapes.dispose();
        batch.dispose();
        font.dispose();

        for (Texture t : textures.values()) {
            t.dispose();
        }
    }
}