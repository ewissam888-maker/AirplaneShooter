package com.model;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;


public class GameData {
    public final int playerHp;
    public final int playerSpeed;
    public final String[] levels;

    public GameData(FileHandle file) {
        JsonValue root = new JsonReader().parse(file);
        playerHp = root.getInt("PlayerHp", 100);
        playerSpeed = root.getInt("PlayerSpeed", 360);
        levels = root.get("levels").asStringArray();
    }
    
    
    
    
}