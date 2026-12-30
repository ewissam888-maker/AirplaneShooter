package com.view;

import java.util.HashMap;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.model.loader.LevelStats;
import com.model.loader.GameData;
import com.model.loader.GameData.LevelConfig;
import com.model.objects.Bonus;
import com.model.objects.Enemy;
import com.model.objects.Explosion;
import com.model.objects.Tir;
import com.model.GameManager;
import com.model.GameState;

public class GameRenderer {

    private static final float HUD_Y = 550f;
    private static final float HUD_WIDTH = 960f;
    private static final float HP_X = 740f;
    private static final float HP_Y = 559f;
    private static final float HP_WIDTH = 200f;
    private static final float HP_HEIGHT = 13f;
    private static final Color HP_TRACK = Color.valueOf("28313D");
    private static final Color HP_BORDER = Color.valueOf("667383");
    private static final Color HP_GREEN = Color.valueOf("43D68B");
    private static final Color HP_AMBER = Color.valueOf("F3B643");
    private static final Color HP_RED = Color.valueOf("F05B61");

    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont hudTitleFont;
    private final BitmapFont hudLabelFont;
    private final GlyphLayout hudLayout = new GlyphLayout();

    private final Map<String, Texture> textures = new HashMap<>();

    private final MenuRenderer menu;
    // Une image chargée une seule fois par thème, réutilisée entre les niveaux.
    private final Map<String, ScrollingBackground> backgrounds = new HashMap<>();
    private LevelConfig shownLevel;
    private GameManager shownGame;
    private float shownHp;
    private final FitViewport viewport = new FitViewport(960, 600);

    public GameRenderer(GameData data) {
        menu = new MenuRenderer(data.theme);

        // Même police que le menu et le bandeau de l'ancien projet.
        FreeTypeFontGenerator generator =
                new FreeTypeFontGenerator(Gdx.files.internal("assets/font.ttf"));
        try {
            FreeTypeFontGenerator.FreeTypeFontParameter parameter =
                    new FreeTypeFontGenerator.FreeTypeFontParameter();
            parameter.size = 20;
            hudTitleFont = generator.generateFont(parameter);
            parameter.size = 15;
            hudLabelFont = generator.generateFont(parameter);
        } finally {
            generator.dispose();
        }
    }

    public void resetBackground() {
        shownLevel = null;
    }

    public void render(GameManager gameManager) {
    	
    	viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    	viewport.apply();
    	batch.setProjectionMatrix(viewport.getCamera().combined);
    	shapes.setProjectionMatrix(viewport.getCamera().combined);
    	
    	
        if (gameManager.getCurrentState() == GameState.LEVEL_TRANSITION
                || gameManager.getCurrentState() == GameState.VICTORY
                || gameManager.getCurrentState() == GameState.GAME_OVER) {
            renderTransition(gameManager);
            return;
        }

        ScreenUtils.clear(0, 0, 0.2f, 1);

        LevelConfig level = gameManager.getCurrentLevelConfig();
        ScrollingBackground background = backgrounds.computeIfAbsent(
                level.theme,
                theme -> new ScrollingBackground(
                        Gdx.files.internal(GameData.backgroundImagePath(theme))));
        if (level != shownLevel) {
            shownLevel = level;
            background.reset();
        }

        // Un dt nul rend le même décor entièrement fixe.
        float backgroundDt = level.animated ? Gdx.graphics.getDeltaTime() : 0f;

        batch.begin();

        background.render(batch, backgroundDt);
        
        
        
	    float invincible = gameManager.getPlayer().getInvincibleTime();
	     
	    boolean cache = (int) (invincible / 0.1f) % 2 == 1;
	    if (!cache) {
	        draw("player.png", gameManager.getPlayer().getHitbox());
	    }

        for (Bonus b : gameManager.getBonuses()) {
            draw(b.getSkin(), b.getHitbox());
        }

        for (Enemy e : gameManager.getEnemies()) {
            draw(e.getSkin(), e.getHitbox());
        }

        batch.end();

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        shapes.setColor(Color.YELLOW);

        for (Tir t : gameManager.getTirs()) {
            Rectangle r = t.getHitbox();
            shapes.rect(r.x, r.y, r.width, r.height);
        }

        shapes.setColor(Color.RED);
        for (Tir t : gameManager.getEnemyTirs()) {
            Rectangle r = t.getHitbox();
            shapes.rect(r.x, r.y, r.width, r.height);
        }

        for (Enemy e : gameManager.getEnemies()) {
            if (e.hasHealthBar()) drawEnemyHealth(e);
        }

        for (Explosion x : gameManager.getExplosions()) {
            drawExplosion(x);
        }

        shapes.end();

        // Le HUD est dessiné en dernier, par-dessus le jeu.
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0, 0, 0, 0.5f);
        shapes.rect(0, HUD_Y, HUD_WIDTH, 50);
        drawHealthBar(gameManager);
        shapes.end();

        batch.begin();
        drawHudTexts(gameManager);
        batch.end();
    }



    private void drawEnemyHealth(Enemy enemy) {
        shapes.setColor(HP_TRACK);
        shapes.rect(280, 532, 400, 10);
        shapes.setColor(HP_RED);
        shapes.rect(280, 532, 400f * enemy.getHp() / enemy.getMaxHp(), 10);
    }

    private void drawExplosion(Explosion explosion) {
        Rectangle r = explosion.getHitbox();
        float x = r.x + r.width / 2;
        float y = r.y + r.height / 2;
        shapes.setColor(Color.ORANGE);
        shapes.circle(x, y, explosion.getRadius());
        shapes.setColor(Color.YELLOW);
        shapes.circle(x, y, explosion.getRadius() / 2);
    }

    private void drawHealthBar(GameManager gameManager) {
        int hp = gameManager.getPlayer().getHp();
        int maxHp = gameManager.getPlayer().getMaxHp();

        if (gameManager != shownGame) {
            shownGame = gameManager;
            shownHp = hp;
        }
        shownHp = Math.max(hp, shownHp - 40 * Gdx.graphics.getDeltaTime());

        float ratio = maxHp > 0 ? MathUtils.clamp(shownHp / maxHp, 0f, 1f) : 0f;
        float actualRatio = maxHp > 0 ? MathUtils.clamp((float) hp / maxHp, 0f, 1f) : 0f;

        // Bordure + fond toujours visible, même lorsque la barre est vide.
        shapes.setColor(HP_BORDER);
        shapes.rect(HP_X - 1, HP_Y - 1, HP_WIDTH + 2, HP_HEIGHT + 2);
        shapes.setColor(HP_TRACK);
        shapes.rect(HP_X, HP_Y, HP_WIDTH, HP_HEIGHT);
        if (ratio > 0f) {
            shapes.setColor(actualRatio > 0.5f ? HP_GREEN
                    : actualRatio > 0.3f ? HP_AMBER : HP_RED);
            shapes.rect(HP_X, HP_Y, HP_WIDTH * ratio, HP_HEIGHT);
        }
    }

    private void drawHudTexts(GameManager gameManager) {
        if (gameManager.getPlayer().getDamageMultiplier() > 1) {
            hudLabelFont.setColor(Color.ORANGE);
            int seconds = (int) Math.ceil(gameManager.getPlayer().getDoubleDamageTime());
            hudLabelFont.draw(batch, "DÉGÂTS x2  " + seconds + " s", 20, 520);
        }

        // temps restant du double tir, sous le bandeau
        if (gameManager.getPlayer().hasDoubleShot()) {
            hudLabelFont.setColor(Color.YELLOW);
            int seconds = (int) Math.ceil(gameManager.getPlayer().getDoubleShotTime());
            hudLabelFont.draw(batch, "TIR x2  " + seconds + " s", 20, 540);
        }

        hudLabelFont.setColor(Color.WHITE);
        hudLabelFont.draw(batch, "ENNEMIS DÉTRUITS  " + gameManager.getLevelStats().getEnemiesDestroyed(), 20, 571);
        hudLabelFont.draw(batch, "SCORE  " + gameManager.getScore(), 20, 592);

        // Le nom dépend du niveau chargé via config.json, pas du renderer.
        String levelName = gameManager.getCurrentLevelConfig().name;
        hudTitleFont.setColor(Color.WHITE);
        hudTitleFont.getData().setScale(1f);
        hudLayout.setText(hudTitleFont, levelName);
        if (hudLayout.width > 440f) {
            hudTitleFont.getData().setScale(440f / hudLayout.width);
        }
        hudTitleFont.draw(batch, levelName, 260, 582, 440, Align.center, false);
        hudTitleFont.getData().setScale(1f);

        String hpText = "VIE  " + gameManager.getPlayer().getHp() + " / " + gameManager.getPlayer().getMaxHp();
        hudLabelFont.draw(batch, hpText, HP_X, 590, HP_WIDTH, Align.center, false);
    }

    private void renderTransition(GameManager gameManager) {

        boolean isGameOver = gameManager.getCurrentState() == GameState.GAME_OVER;

        if (isGameOver) {
            ScreenUtils.clear(0.2f, 0.05f, 0.05f, 1);
        } else {
            ScreenUtils.clear(0, 0, 0.15f, 1);
        }

        LevelConfig config = gameManager.getCurrentLevelConfig();
        LevelStats stats = gameManager.getLevelStats();
        float width = HUD_WIDTH;
        float y = 480f;
        float spacing = 38f;

        batch.begin();

        hudTitleFont.getData().setScale(1.4f);
        if (isGameOver) {
            hudTitleFont.setColor(Color.SALMON);
            hudTitleFont.draw(batch, config.gameOverTitle, 0, y, width, Align.center, false);
        } else {
            hudTitleFont.setColor(Color.WHITE);
            hudTitleFont.draw(batch, config.transitionTitle, 0, y, width, Align.center, false);
        }
        y -= spacing * 1.4f;

        hudLabelFont.setColor(Color.WHITE);
        hudLabelFont.getData().setScale(1.2f);
        hudLabelFont.draw(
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
            String line = formatStatLine(key, stats, gameManager.getScore());
            if (line != null) {
                hudLabelFont.draw(batch, line, 0, y, width, Align.center, false);
                y -= spacing;
            }
        }

        y -= spacing * 0.6f;

        if (!isGameOver) {
            if (gameManager.hasNextLevel()) {
                hudLabelFont.setColor(Color.CYAN);
                hudLabelFont.draw(batch, "Niveau suivant : " + gameManager.getNextLevelName(), 0, y, width, Align.center, false);
            } else {
                hudLabelFont.setColor(Color.GOLD);
                hudLabelFont.draw(batch, "Tous les niveaux sont terminés !", 0, y, width, Align.center, false);
            }
            y -= spacing * 1.5f;
        }

        hudLabelFont.setColor(Color.LIGHT_GRAY);
        String prompt = (!isGameOver && gameManager.hasNextLevel())
                ? "ENTRÉE ou clic pour continuer..."
                : "ENTRÉE ou clic pour revenir au menu...";
        hudLabelFont.draw(batch, prompt, 0, y, width, Align.center, false);

        hudTitleFont.getData().setScale(1f);
        hudLabelFont.getData().setScale(1f);
        batch.end();
    }

    private String formatStatLine(String key, LevelStats stats, int score) {
        switch (key) {
            case "hpLost":
            case "livesLost":
                return "Points de vie perdus : " + stats.getHpLost();
            case "score":
                return "Score : " + score;
            case "enemiesMissed":
                return "Vaisseaux ennemis échappés : " + stats.getEnemiesMissed();
            case "enemiesDestroyed":
                return "Vaisseaux ennemis détruits : " + stats.getEnemiesDestroyed();
            default:
                return null;
        }
    }

    public void renderMenu(int record) {
        menu.render(record);
    }

    public boolean isOnPlayButton(int screenX, int screenY) {
        return menu.isOnStartButton(screenX, screenY);
    }

    private void draw(String skin, Rectangle r) {

        if (!textures.containsKey(skin)) {
            FileHandle file = Gdx.files.internal("assets/images/" + skin);
            textures.put(skin, file.exists() ? new Texture(file) : null);
        }

        Texture texture = textures.get(skin);
        if (texture == null) return;

        batch.draw(texture, r.x, r.y, r.width, r.height);
    }

    public void dispose() {
        menu.dispose();
        backgrounds.values().forEach(ScrollingBackground::dispose);

        shapes.dispose();
        batch.dispose();
        hudTitleFont.dispose();
        hudLabelFont.dispose();

        for (Texture t : textures.values()) {
            if (t != null) t.dispose();
        }
    }
}