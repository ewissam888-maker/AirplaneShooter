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
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.Align;

import com.model.Enemy;
import com.model.GameManager;
import com.model.Tir;

public class GameRenderer {

    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();
    private String background = "background.jpg";

    private final Map<String, Texture> textures = new HashMap<>();

    private final Rectangle playButton = new Rectangle();
    private final Rectangle quitButton = new Rectangle();

    public void setBackground(String name) {
        background = name;
    }

    // Affichage du jeu
    public void render(GameManager GM) {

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

        shapes.setColor(Color.GREEN);

        for (int i = 0; i < GM.getLives(); i++) {
            shapes.rect(10 + i * 25, 570, 18, 18);
        }

        shapes.end();
    }

    // Affichage du menu
    public void renderMenu() {

        ScreenUtils.clear(0, 0, 0, 1);

        float width = Gdx.graphics.getWidth();
        float height = Gdx.graphics.getHeight();

        // Position des boutons
        playButton.set(
            width / 2 - 120, height / 2 - 30, 240, 50
        );

        quitButton.set(
            width / 2 - 120, height / 2 - 100, 240, 50
        );

        // Position de la souris
        float mouseX = Gdx.input.getX();
        float mouseY = height - Gdx.input.getY();

        // Image de fond
        batch.begin();

        draw("menu_background.png",
             new Rectangle(0, 0, width, height));

        batch.end();

        // Dessiner les boutons
        shapes.begin(ShapeRenderer.ShapeType.Filled);

        // Bouton JOUER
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

        // Bouton QUITTER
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

        // Affichage du texte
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

    // Centrer les textes des boutons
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

    // Détecter un clic sur JOUER
    public boolean isPlayButtonClicked() {

        return Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)
            && playButton.contains(
                Gdx.input.getX(),
                Gdx.graphics.getHeight() - Gdx.input.getY()
            );
    }

    // Détecter un clic sur QUITTER
    public boolean isQuitButtonClicked() {

        return Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)
            && quitButton.contains(
                Gdx.input.getX(),
                Gdx.graphics.getHeight() - Gdx.input.getY()
            );
    }

    // Charger et afficher les images
    private void draw(String skin, Rectangle r) {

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