package com.controller;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.model.GameManager;
import com.view.GameRenderer;

import com.model.LevelLoader;
import com.model.GameData;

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
        GM = new GameManager(LevelLoader.load(data.levels[level]),
                             data.lives, data.playerSpeed);
    }

    @Override
    public void render() {
    	
    	if (state == State.MENU) {
            renderer.renderMenu();
            if (Gdx.input.isKeyJustPressed(Keys.SPACE)) {
                newGame();
                state = State.PLAYING;
            }
            return;
        }
    	
    	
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
        if (GM.getLives() <= 0) {
            state = State.MENU;              // perdu
        } else if (GM.getEnemies().isEmpty()) {
            level++;
            if (level < data.levels.length) {
                newGame();                   // niveau suivant
            } else {
                state = State.MENU;          // jeu terminé
            }
        }
        renderer.render(GM);
    }
    
    

    @Override
    public void dispose() {
        renderer.dispose();
    }
}