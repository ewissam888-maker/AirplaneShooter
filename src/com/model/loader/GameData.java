package com.model.loader;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.text.Normalizer;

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
    public final String theme;
    public final boolean animated;
    public final List<LevelConfig> levels = new ArrayList<>();

    public GameData(FileHandle file) {
        JsonValue root = new JsonReader().parse(file);
        playerHp = root.getInt("PlayerHp", 100);
        playerSpeed = root.getInt("PlayerSpeed", 360);
        maxEnemiesMissed = root.getInt("maxEnemiesMissed", 3);

        // Les réglages du décor s'appliquent à tous les niveaux de la partie.
        String selectedTheme = "space";
        boolean selectedAnimation = true;
        String settingsPath = "assets/maps/GameSettings.tmx";
        if (Gdx.files.internal(settingsPath).exists()) {
            TiledMap settings = new TmxMapLoader().load(settingsPath);
            try {
                Object themeValue = settings.getProperties().get("theme");
                if (themeValue instanceof String) {
                    selectedTheme = normalizeTheme((String) themeValue);
                }
                Object animationValue = settings.getProperties().get("animated");
                if (animationValue instanceof Boolean) {
                    selectedAnimation = (Boolean) animationValue;
                } else if (animationValue != null) {
                    System.err.println("GameSettings.tmx : animated doit être un Bool.");
                }
            } finally {
                settings.dispose();
            }
        } else {
            System.err.println("GameSettings.tmx absent : espace animé par défaut.");
        }

        // L'espace utilise le décor procédural existant. Les autres thèmes
        // sont des images, chargées par leur nom (sans ajouter de code Java).
        if (!selectedTheme.matches("[a-z0-9_-]+")
                || !Gdx.files.internal(
                    backgroundImagePath(selectedTheme)).exists()) {
            System.err.println("Thème inconnu : " + selectedTheme + " ; espace utilisé.");
            selectedTheme = "space";
        }

        theme = selectedTheme;
        animated = selectedAnimation;
        System.out.println("Theme : " + theme);
        System.out.println("Animated : " + animated);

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

            levels.add(new LevelConfig(
                id,
                lvl.getString("name", defaultName),
                lvl.getString("mapFile"),
                lvl.getString("transitionTitle", defaultName + " terminé"),
                lvl.getString("gameOverTitle", "Défaite - " + defaultName + " échoué"),
                lvl.getInt("maxEnemiesMissed", maxEnemiesMissed),
                lvl.getBoolean("requireKeyPress", true),
                stats
            ));
        }
    }

    private static String normalizeTheme(String value) {
        String name = Normalizer.normalize(value.trim().toLowerCase(Locale.ROOT),
                Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        if (name.equals("espace")) return "space";
        if (name.equals("volcano")) return "volcan";
        return name;
    }

    public static String backgroundImagePath(String theme) {
        return "assets/images/backgrounds/" + theme + ".png";
    }
}
