package com.view;

import java.util.HashMap;
import java.util.Map;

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
import com.model.loader.GameData;

/** Menu avec le thème choisi dans Tiled et une animation toujours active. */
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
    private final ScrollingBackground imageBackground;

    private int screenWidth = -1;
    private int screenHeight = -1;
    private float ratio = 1;

    MenuRenderer(String theme) {
        imageBackground = new ScrollingBackground(
            Gdx.files.internal(
                GameData.backgroundImagePath(theme)
            )
        );
    }

    void render(int record) {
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

        ScreenUtils.clear(0, 0, 0, 1);
        viewport.apply();
        shapes.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        // Toujours utiliser le temps réel, indépendamment de animated.
        float dt = Gdx.graphics.getDeltaTime();

        batch.begin();
        imageBackground.render(batch, dt);
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        
        shapes.setColor(0, 0.67f, 0.86f, 1);
        roundRect(button.x, button.y, button.width, button.height, 28);
        shapes.end();

        batch.begin();
        center("AIRPLANE SHOOTER", 450, 4.2f, Color.CYAN);
        center("Détruis les ennemis avant qu'ils ne t'atteignent !", 370, 1.3f, Color.WHITE);
        center("Flèches : se déplacer     ESPACE : tirer", 300, 1.3f, Color.WHITE);
        center("Record : " + record, 260, 1.3f, Color.GOLD);
        center("START", 182, 1.6f, Color.NAVY);
        batch.end();

        // Ne pas modifier le viewport utilisé par le rendu actuel des niveaux.
        HdpiUtils.glViewport(0, 0, width, height);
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
        if (imageBackground != null) imageBackground.dispose();
        clearFonts();
        generator.dispose();
        shapes.dispose();
        batch.dispose();
    }
}
