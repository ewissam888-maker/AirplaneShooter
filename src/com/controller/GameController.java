package com.controller;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;

import com.model.GameData;
import com.model.GameManager;
import com.model.GameState;
import com.view.GameRenderer;

public class GameController extends ApplicationAdapter {

    private GameManager GM;
    private GameRenderer renderer;
    private GameData data;

    private enum AppState { MENU, IN_GAME }

    private AppState appState = AppState.MENU;

    @Override
    public void create() {
        data = new GameData(Gdx.files.internal("assets/config.json"));
        renderer = new GameRenderer();
    }

    private void newGame() {
        GM = new GameManager(data);
        renderer.setBackground(GM.getCurrentBackground());
    }

    @Override
    public void render() {

        if (appState == AppState.MENU) {

            renderer.renderMenu();

            if (renderer.isPlayButtonClicked()) {
                newGame();
                appState = AppState.IN_GAME;
            } else if (renderer.isQuitButtonClicked()) {
                Gdx.app.exit();
            }

            return;
        }

        GameState state = GM.getCurrentState();

        if (state == GameState.PLAYING) {
            float dx = 0, dy = 0;

            if (Gdx.input.isKeyPressed(Keys.LEFT))  dx = -1;
            if (Gdx.input.isKeyPressed(Keys.RIGHT)) dx = 1;
            if (Gdx.input.isKeyPressed(Keys.DOWN))  dy = -1;
            if (Gdx.input.isKeyPressed(Keys.UP))    dy = 1;

            GM.getPlayer().setDirection(dx, dy);

            if (Gdx.input.isKeyJustPressed(Keys.SPACE)) {
                GM.shoot();
            }

            GM.update(Gdx.graphics.getDeltaTime());
            renderer.setBackground(GM.getCurrentBackground());

        } else if (state == GameState.LEVEL_TRANSITION) {
            boolean confirm = !GM.getCurrentLevelConfig().requireKeyPress
                    || Gdx.input.isKeyJustPressed(Keys.ENTER);
            if (confirm) {
                GM.confirmTransition();
                if (GM.getCurrentState() == GameState.VICTORY) {
                    appState = AppState.MENU;
                    return;
                }
                renderer.setBackground(GM.getCurrentBackground());
            }

        } else if (state == GameState.GAME_OVER) {
            if (Gdx.input.isKeyJustPressed(Keys.ENTER)) {
                appState = AppState.MENU;
                return;
            }
        }

        renderer.render(GM);
    }

    @Override
    public void dispose() {
        renderer.dispose();
    }
}