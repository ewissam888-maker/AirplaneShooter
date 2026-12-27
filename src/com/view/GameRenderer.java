package com.view;

import java.util.HashMap;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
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
    private final BitmapFont font = new BitmapFont();
    private final BitmapFont hudTitleFont;
    private final BitmapFont hudLabelFont;
    private final GlyphLayout hudLayout = new GlyphLayout();

    private final Map<String, Texture> textures = new HashMap<>();

    private final MenuRenderer menu;
    private final boolean backgroundAnimated;
    private final ScrollingBackground imageBackground;
    private GameManager shownGame;
    private float shownHp;

    public GameRenderer(GameData data) {
        menu = new MenuRenderer(data.theme);
        backgroundAnimated = data.animated;
        if ("space".equals(data.theme)) {
        	imageBackground = new ScrollingBackground(
        		    Gdx.files.internal(
        		        GameData.backgroundImagePath(data.theme)
        		    )
        		);
        } else {
            imageBackground = new ScrollingBackground(
                    Gdx.files.internal(GameData.backgroundImagePath(data.theme)));
        }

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
        imageBackground.reset();
    }

    public void render(GameManager GM) {

        if (GM.getCurrentState() == GameState.LEVEL_TRANSITION
                || GM.getCurrentState() == GameState.VICTORY
                || GM.getCurrentState() == GameState.GAME_OVER) {
            renderTransition(GM);
            return;
        }

        ScreenUtils.clear(0, 0, 0.2f, 1);

        // Un dt nul rend le même décor entièrement fixe.
        float backgroundDt = backgroundAnimated
                ? Gdx.graphics.getDeltaTime()
                : 0f;

        batch.begin();

        imageBackground.render(batch, backgroundDt);

        if (imageBackground != null) {
            imageBackground.render(batch, backgroundDt);
        }

        draw("player.png", GM.getPlayer().getHitbox());

        for (Bonus b : GM.getBonuses()) {
            draw(b.getSkin(), b.getHitbox());
        }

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

        shapes.setColor(Color.RED);
        for (Tir t : GM.getBossTirs()) {
            Rectangle r = t.getHitbox();
            shapes.rect(r.x, r.y, r.width, r.height);
        }

        shapes.end();

        // Le HUD est dessiné en dernier, par-dessus le jeu.
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0, 0, 0, 0.5f);
        shapes.rect(0, HUD_Y, HUD_WIDTH, 50);
        drawHealthBar(GM);
        shapes.end();

        batch.begin();
        drawHudTexts(GM);
        batch.end();
    }



    private void drawHealthBar(GameManager GM) {
        int hp = GM.getPlayer().getHp();
        int maxHp = GM.getPlayer().getMaxHp();

        if (GM != shownGame) {
            shownGame = GM;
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

    private void drawHudTexts(GameManager GM) {
        if (GM.getPlayer().getDamageMultiplier() > 1) {
            hudLabelFont.setColor(Color.ORANGE);
            int seconds = (int) Math.ceil(GM.getPlayer().getDoubleDamageTime());
            hudLabelFont.draw(batch, "DÉGÂTS x2  " + seconds + " s", 20, 520);
        }

        // temps restant du double tir, sous le bandeau
        if (GM.getPlayer().hasDoubleShot()) {
            hudLabelFont.setColor(Color.YELLOW);
            int seconds = (int) Math.ceil(GM.getPlayer().getDoubleShotTime());
            hudLabelFont.draw(batch, "TIR x2  " + seconds + " s", 20, 540);
        }

        hudLabelFont.setColor(Color.WHITE);
        hudLabelFont.draw(batch, "ENNEMIS DÉTRUITS  " + GM.getLevelStats().getEnemiesDestroyed(), 20, 582);

        // Le nom dépend du niveau chargé via config.json, pas du renderer.
        String levelName = GM.getCurrentLevelConfig().name;
        hudTitleFont.setColor(Color.WHITE);
        hudTitleFont.getData().setScale(1f);
        hudLayout.setText(hudTitleFont, levelName);
        if (hudLayout.width > 440f) {
            hudTitleFont.getData().setScale(440f / hudLayout.width);
        }
        hudTitleFont.draw(batch, levelName, 260, 582, 440, Align.center, false);
        hudTitleFont.getData().setScale(1f);

        String hpText = "VIE  " + GM.getPlayer().getHp() + " / " + GM.getPlayer().getMaxHp();
        hudLabelFont.draw(batch, hpText, HP_X, 590, HP_WIDTH, Align.center, false);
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
        imageBackground.dispose();

        shapes.dispose();
        batch.dispose();
        font.dispose();
        hudTitleFont.dispose();
        hudLabelFont.dispose();

        for (Texture t : textures.values()) {
            t.dispose();
        }
    }
}