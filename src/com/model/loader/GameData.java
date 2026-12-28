package com.model.loader;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;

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
        public final boolean requireKeyPress;
        public final List<String> displayedStats;
        public final String theme;
        public final boolean animated;

        public LevelConfig(int id, String name, String mapFile, String transitionTitle,
                           String gameOverTitle,
                           boolean requireKeyPress, List<String> displayedStats,
                           String theme, boolean animated) {
            this.id = id;
            this.name = name;
            this.mapFile = mapFile;
            this.transitionTitle = transitionTitle;
            this.gameOverTitle = gameOverTitle;
            this.requireKeyPress = requireKeyPress;
            this.displayedStats = displayedStats;
            this.theme = theme;
            this.animated = animated;
        }
    }

    public final int playerHp;
    public final int playerSpeed;
    public final String theme;
    public final boolean animated;
    public final List<LevelConfig> levels = new ArrayList<>();

    public GameData(FileHandle file) {
        JsonValue root = new JsonReader().parse(file);
        playerHp = root.getInt("PlayerHp", 100);
        playerSpeed = root.getInt("PlayerSpeed", 360);

        // GameSettings.tmx : décor du menu, et valeurs par défaut des niveaux.
        Background menu = new Background("space.png", true);
        String settingsPath = "assets/maps/GameSettings.tmx";
        if (Gdx.files.internal(settingsPath).exists()) {
            menu = readBackground(settingsPath, menu);
        } else {
            System.err.println("GameSettings.tmx absent : espace animé par défaut.");
        }
        theme = menu.theme;
        animated = menu.animated;

        for (JsonValue lvl : root.get("levels")) {
            List<String> stats = new ArrayList<>();
            JsonValue statsArray = lvl.get("displayedStats");
            if (statsArray != null) {
                for (String s : statsArray.asStringArray()) {
                    stats.add(s);
                }
            } else {
                stats.addAll(Arrays.asList("hpLost", "enemiesMissed", "enemiesDestroyed"));
            }

            int id = lvl.getInt("id", levels.size() + 1);
            String defaultName = "Niveau " + id;

            // Chaque niveau peut définir son décor dans son fichier Tiled.
            Background background = readBackground(lvl.getString("mapFile"), menu);

            levels.add(new LevelConfig(
                id,
                lvl.getString("name", defaultName),
                lvl.getString("mapFile"),
                lvl.getString("transitionTitle", defaultName + " terminé"),
                lvl.getString("gameOverTitle", "Défaite - " + defaultName + " échoué"),
                lvl.getBoolean("requireKeyPress", true),
                stats,
                background.theme,
                background.animated
            ));
        }
    }

    private static class Background {
        final String theme;
        final boolean animated;

        Background(String theme, boolean animated) {
            this.theme = theme;
            this.animated = animated;
        }
    }

    /** Lit les propriétés de carte "theme" et "animated" d'un fichier Tiled. */
    private static Background readBackground(String mapPath, Background fallback) {
        String theme = fallback.theme;
        boolean animated = fallback.animated;

        TiledMap map = new TmxMapLoader().load(mapPath);
        try {
            Object themeValue = map.getProperties().get("theme");
            if (themeValue instanceof String) {
                FileHandle image = Gdx.files.internal(backgroundImagePath((String) themeValue));
                if (image.exists() && !image.isDirectory()) {
                    theme = (String) themeValue;
                } else {
                    System.err.println(mapPath + " : thème inconnu " + themeValue
                            + " ; " + theme + " utilisé.");
                }
            }
            Object animationValue = map.getProperties().get("animated");
            if (animationValue instanceof Boolean) {
                animated = (Boolean) animationValue;
            } else if (animationValue != null) {
                System.err.println(mapPath + " : animated doit être un Bool.");
            }
        } finally {
            map.dispose();
        }
        return new Background(theme, animated);
    }

    /** Chemin d'une image de décor ; "theme" est le nom du fichier avec son extension. */
    public static String backgroundImagePath(String theme) {
        return "assets/images/backgrounds/" + theme;
    }
}
