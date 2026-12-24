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
import com.badlogic.gdx.utils.ScreenUtils;
import com.model.Enemy;
import com.model.GameManager;
import com.model.Tir;

public class GameRenderer {

    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();
    private final Map<String, Texture> textures = new HashMap<>();

    public void render(GameManager GM) {
        ScreenUtils.clear(0, 0, 0.2f, 1);

        // images : joueur et ennemis
        batch.begin();
        draw("player.png", GM.getPlayer().getHitbox());
        for (Enemy e : GM.getEnemies()) {
            draw(e.getSkin(), e.getHitbox());
        }
        batch.end();

        // formes : tirs et vies
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(Color.YELLOW);
        for (Tir t : GM.getTirs()) {
            Rectangle r = t.getHitbox();
            shapes.rect(r.x, r.y, r.width, r.height);
        }
        shapes.setColor(Color.GREEN);
        for (int i = 0; i < GM.getLives(); i++) {
            shapes.rect(10 + i * 25, 570, 18, 18);
        }
        shapes.end();
    }

    public void renderMenu() {
        ScreenUtils.clear(0, 0, 0, 1);
        batch.begin();
        font.draw(batch, "AIRPLANE SHOOTER", 400, 350);
        font.draw(batch, "Appuie sur Espace", 405, 300);
        batch.end();
    }

    /** Charge chaque image une seule fois, puis la réutilise. */
    private void draw(String skin, Rectangle r) {
        Texture texture = textures.computeIfAbsent(skin,
                name -> new Texture(Gdx.files.internal("assets/images/" + name)));
        batch.draw(texture, r.x, r.y, r.width, r.height);
    }

    public void dispose() {
        shapes.dispose();
        batch.dispose();
        font.dispose();
        for (Texture t : textures.values()) t.dispose();
    }
}