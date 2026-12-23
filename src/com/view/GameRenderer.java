package com.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.ScreenUtils;
import com.model.Tir;
import com.model.GameManager;
import com.model.Enemy;

public class GameRenderer {

    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();
    
    public void render(GameManager GM) {
        ScreenUtils.clear(0, 0, 0.2f, 1);
        shapes.begin(ShapeRenderer.ShapeType.Filled);

        shapes.setColor(Color.SKY);
        draw(GM.getPlayer().getHitbox());

        shapes.setColor(Color.YELLOW);
        for (Tir t : GM.getTirs()) {
            draw(t.getHitbox());
        }
        
        
        shapes.setColor(Color.RED);
        for (Enemy e : GM.getEnemies()) {
            draw(e.getHitbox());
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

    private void draw(Rectangle r) {
        shapes.rect(r.x, r.y, r.width, r.height);
    }

    public void dispose() {
        shapes.dispose();
    }
}