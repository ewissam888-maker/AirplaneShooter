package com.view;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.HdpiUtils;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

/** Menu de la version précédente, indépendant de la logique du jeu. */
final class MenuRenderer {
    private static final float W = 960f;
    private static final float H = 600f;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(W, H, camera);
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch = new SpriteBatch();
    private final FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(Gdx.files.internal("assets/font.ttf"));
    private final Map<Integer, BitmapFont> fonts = new HashMap<>();
    private final GlyphLayout layout = new GlyphLayout();
    private final Rectangle button = new Rectangle(W / 2 - 110, 144, 220, 56);
    private final float[][] stars = new float[120][3];
    private final Color bottom = new Color(0x22123eff);
    private final Color top = new Color(0x080a20ff);

    private int screenWidth = -1;
    private int screenHeight = -1;
    private float ratio = 1;
    private float time;

    MenuRenderer() {
        // Mêmes positions initiales que dans Sprites.java de l'ancien projet.
        Random random = new Random(1);
        for (float[] star : stars) {
            star[0] = random.nextInt((int) W);
            star[1] = random.nextInt((int) H);
            star[2] = 1 + random.nextInt(3);
        }
    }

    void render() {
        int width = Gdx.graphics.getWidth();
        int height = Gdx.graphics.getHeight();
        if (width <= 0 || height <= 0) return;

        if (width != screenWidth || height != screenHeight) {
            viewport.update(width, height, true);
            screenWidth = width;
            screenHeight = height;
            float newRatio = viewport.getScreenHeight() / H;
            if (newRatio > 0 && newRatio != ratio) {
                clearFonts();
                ratio = newRatio;
            }
        }
        time += Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f);

        ScreenUtils.clear(0, 0, 0, 1);
        viewport.apply();
        shapes.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        drawBackground();
        shapes.setColor(0, 0.67f, 0.86f, 1);
        roundRect(button.x, button.y, button.width, button.height, 28);
        shapes.end();

        batch.begin();
        center("AIRPLANE SHOOTER", 450, 4.2f, Color.CYAN);
        center("Détruis les ennemis avant qu'ils ne t'atteignent !", 370, 1.3f, Color.WHITE);
        center("Flèches : se déplacer     ESPACE : tirer", 300, 1.3f, Color.WHITE);
        // Le système de record de l'ancien jeu sera repris dans une étape dédiée.
        center("Record : -", 260, 1.3f, Color.GOLD);
        center("START", 182, 1.6f, Color.NAVY);
        batch.end();

        // Ne pas modifier le viewport utilisé par le rendu actuel des niveaux.
        HdpiUtils.glViewport(0, 0, width, height);
    }

    private void drawBackground() {
        shapes.rect(0, 0, W, H, bottom, bottom, top, top);
        shapes.setColor(0.2f, 0.22f, 0.45f, 1);
        shapes.circle(765, 125, 85, 48);
        shapes.setColor(0.25f, 0.31f, 0.58f, 1);
        shapes.circle(750, 140, 62, 48);

        for (float[] star : stars) {
            float x = (star[0] - 25 * star[2] * time) % W;
            if (x < 0) x += W;
            shapes.setColor(1, 1, 1, 0.25f * star[2]);
            shapes.circle(x, star[1], star[2] * 0.6f + 0.4f, 8);
        }
    }

    private void roundRect(float x, float y, float w, float h, float radius) {
        float k = Math.min(radius, Math.min(w, h) / 2);
        shapes.rect(x + k, y, w - 2 * k, h);
        shapes.rect(x, y + k, w, h - 2 * k);
        shapes.circle(x + k, y + k, k, 16);
        shapes.circle(x + w - k, y + k, k, 16);
        shapes.circle(x + k, y + h - k, k, 16);
        shapes.circle(x + w - k, y + h - k, k, 16);
    }

    private void center(String value, float y, float scale, Color color) {
        BitmapFont font = fonts.computeIfAbsent(Math.max(8, Math.round(15 * scale * ratio)), size -> {
            FreeTypeFontGenerator.FreeTypeFontParameter parameter =
                    new FreeTypeFontGenerator.FreeTypeFontParameter();
            parameter.size = size;
            BitmapFont f = generator.generateFont(parameter);
            f.getData().setScale(1 / ratio);
            f.setUseIntegerPositions(false);
            return f;
        });
        font.setColor(color);
        layout.setText(font, value);
        font.draw(batch, layout, W / 2 - layout.width / 2, y);
    }

    boolean isStartClicked() {
        if (screenWidth <= 0 || screenHeight <= 0
                || !Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) return false;
        Vector2 point = viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
        return button.contains(point.x, point.y);
    }

    private void clearFonts() {
        fonts.values().forEach(BitmapFont::dispose);
        fonts.clear();
    }

    void dispose() {
        clearFonts();
        generator.dispose();
        shapes.dispose();
        batch.dispose();
    }
}
