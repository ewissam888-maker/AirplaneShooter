package com.controller;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Input.Keys;
import com.model.GameManager;
import com.model.GameState;
import com.model.loader.GameData;
import com.model.loader.RecordFile;
import com.view.GameRenderer;

public class GameController extends ApplicationAdapter {

    private GameManager gameManager;
    private GameRenderer renderer;
    private GameData data;
    private RecordFile recordFile;
    private float transitionTime;

    private enum AppState { MENU, IN_GAME }

    private AppState appState = AppState.MENU;

    @Override
    public void create() {
        data = new GameData(Gdx.files.internal("assets/config.json"));
        renderer = new GameRenderer(data);
        recordFile = new RecordFile(Gdx.files.local("record.json"));
    }

    private void newGame() {
        gameManager = new GameManager(data);
        renderer.resetBackground();
    }

    @Override
    public void render() {

        if (appState == AppState.MENU) {

            renderer.renderMenu(recordFile.getRecord());

            if (Gdx.input.isKeyJustPressed(Keys.ENTER) || isPlayButtonClicked()) {
                newGame();
                appState = AppState.IN_GAME;
            }

            return;
        }

        GameState state = gameManager.getCurrentState();

        if (state == GameState.PLAYING) {
            float dx = 0, dy = 0;

            if (Gdx.input.isKeyPressed(Keys.LEFT))  dx = -1;
            if (Gdx.input.isKeyPressed(Keys.RIGHT)) dx = 1;
            if (Gdx.input.isKeyPressed(Keys.DOWN))  dy = -1;
            if (Gdx.input.isKeyPressed(Keys.UP))    dy = 1;

            gameManager.getPlayer().setDirection(dx, dy);

            if (Gdx.input.isKeyJustPressed(Keys.SPACE)) {
                gameManager.shoot();
            }

            gameManager.update(Gdx.graphics.getDeltaTime());
            if (gameManager.getCurrentState() != GameState.PLAYING) {
                recordFile.save(gameManager.getScore());
            }

        } else if (state == GameState.LEVEL_TRANSITION) {
        	transitionTime += Gdx.graphics.getDeltaTime();   
        	boolean confirm = gameManager.getCurrentLevelConfig().requireKeyPress
        	        ? isConfirmPressed()        // true : on attend le joueur
        	        : transitionTime >= 2f;     // false : on attend 2 secondes
            if (confirm) {
            	transitionTime = 0; 
                gameManager.confirmTransition();
                if (gameManager.getCurrentState() == GameState.VICTORY) {
                    appState = AppState.MENU;
                    return;
                }
            }

        } else if (state == GameState.GAME_OVER) {
            if (isConfirmPressed()) {
                appState = AppState.MENU;
                return;
            }
        }

        renderer.render(gameManager);
    }

    private boolean isPlayButtonClicked() {
        return Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)
                && renderer.isOnPlayButton(Gdx.input.getX(), Gdx.input.getY());
    }

    private boolean isConfirmPressed() {
        return Gdx.input.isKeyJustPressed(Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Keys.NUMPAD_ENTER)
                || Gdx.input.justTouched();
    }

    @Override
    public void dispose() {
    	if (gameManager != null) recordFile.save(gameManager.getScore());
        renderer.dispose();
    }
}