package com.controller;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;

import com.model.GameManager;
import com.model.LevelLoader;
import com.model.GameData;
import com.view.GameRenderer;

public class GameController extends ApplicationAdapter {

    private GameManager GM;
    private GameRenderer renderer;
    private GameData data;

    private int level = 0;

    private enum State { MENU, PLAYING }

    private State state = State.MENU;

    @Override
    public void create() {

        data = new GameData(Gdx.files.internal("assets/config.json"));
        renderer = new GameRenderer();
    }

    private void newGame() {

        GM = new GameManager(
                LevelLoader.load(data.levels[level]),
                data.playerHp,
                data.playerSpeed
        );
        renderer.setBackground(LevelLoader.loadBackground(data.levels[level]));
    }

    @Override
    public void render() {

        // Gestion du menu
        if (state == State.MENU) {

            renderer.renderMenu();

            // Bouton JOUER
            if (renderer.isPlayButtonClicked()) {

                level = 0;
                newGame();
                state = State.PLAYING;

                // Bouton QUITTER
            } else if (renderer.isQuitButtonClicked()) {

                Gdx.app.exit();
            }

            return;
        }

        // Déplacement du joueur
        float dx = 0, dy = 0;

        if (Gdx.input.isKeyPressed(Keys.LEFT))  dx = -1;
        if (Gdx.input.isKeyPressed(Keys.RIGHT)) dx = 1;
        if (Gdx.input.isKeyPressed(Keys.DOWN))  dy = -1;
        if (Gdx.input.isKeyPressed(Keys.UP))    dy = 1;

        GM.getPlayer().setDirection(dx, dy);

        // Tirer avec Espace
        if (Gdx.input.isKeyJustPressed(Keys.SPACE)) {
            GM.shoot();
        }

        GM.update(Gdx.graphics.getDeltaTime());

        // Vérifier si le joueur a perdu
        if (GM.isGameOver()) {

            state = State.MENU;

        } else if (GM.getEnemies().isEmpty()) {

            level++;

            if (level < data.levels.length) {

                newGame();

            } else {

                state = State.MENU;
            }
        }

        renderer.render(GM);
    }

    @Override
    public void dispose() {
        renderer.dispose();
    }
}