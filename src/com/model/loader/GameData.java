package com.model.loader;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

public class GameData {

    public static class LevelConfig {
        public final int id;
        public final String name;
        public final String mapFile;
        public final String transitionTitle;
        public final String gameOverTitle;
        public final int maxEnemiesMissed;
        public final boolean requireKeyPress;
        public final List<String> displayedStats;

        public LevelConfig(int id, String name, String mapFile, String transitionTitle,
                           String gameOverTitle, int maxEnemiesMissed,
                           boolean requireKeyPress, List<String> displayedStats) {
            this.id = id;
            this.name = name;
            this.mapFile = mapFile;
            this.transitionTitle = transitionTitle;
            this.gameOverTitle = gameOverTitle;
            this.maxEnemiesMissed = maxEnemiesMissed;
            this.requireKeyPress = requireKeyPress;
            this.displayedStats = displayedStats;
        }
    }

    public final int playerHp;
    public final int playerSpeed;
    public final int maxEnemiesMissed;
    public final List<LevelConfig> levels = new ArrayList<>();

    public GameData(FileHandle file) {
        JsonValue root = new JsonReader().parse(file);
        playerHp = root.getInt("PlayerHp", 100);
        playerSpeed = root.getInt("PlayerSpeed", 360);
        maxEnemiesMissed = root.getInt("maxEnemiesMissed", 3);

        for (JsonValue lvl : root.get("levels")) {
            List<String> stats = new ArrayList<>();
            JsonValue statsArray = lvl.get("displayedStats");
            if (statsArray != null) {
                for (String s : statsArray.asStringArray()) {
                    stats.add(s);
                }
            }

            levels.add(new LevelConfig(
                lvl.getInt("id"),
                lvl.getString("name"),
                lvl.getString("mapFile"),
                lvl.getString("transitionTitle", "Niveau terminé"),
                lvl.getString("gameOverTitle", "Défaite !"),
                lvl.getInt("maxEnemiesMissed", maxEnemiesMissed),
                lvl.getBoolean("requireKeyPress", true),
                stats
            ));
        }
    }
}