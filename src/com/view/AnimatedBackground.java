package com.view;

import java.util.Random;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public final class AnimatedBackground {

    private static final float WIDTH = 960f;
    private static final float HEIGHT = 600f;

    private static final Color BOTTOM = Color.valueOf("22123E");
    private static final Color TOP = Color.valueOf("080A20");

    private static final float[] SPEEDS = {15f, 35f, 70f};
    private static final float[] SIZES = {0.8f, 1.3f, 2f};

    private static final Color[] STAR_COLORS = {
        Color.valueOf("6D7194"),
        Color.valueOf("A9B6D7"),
        Color.valueOf("EDF4FF")
    };

    private static final Color PLANET_DARK = Color.valueOf("32396F");
    private static final Color PLANET_LIGHT = Color.valueOf("465594");

    private final float[][] stars = new float[140][3];
    private float planetX = 765f;

    public AnimatedBackground() {
        Random random = new Random(1);

        for (float[] star : stars) {
            star[0] = random.nextFloat() * WIDTH;
            star[1] = random.nextFloat() * HEIGHT;
            star[2] = random.nextInt(3);
        }
    }

    public void render(ShapeRenderer shapes, float dt) {
        dt = Math.min(dt, 0.1f);

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        // Dégradé spatial
        shapes.rect(0, 0, WIDTH, HEIGHT,
                    BOTTOM, BOTTOM, TOP, TOP);

        // Déplacement des étoiles
        for (float[] star : stars) {
            int layer = (int) star[2];

            star[0] -= SPEEDS[layer] * dt;

            if (star[0] < -3f) {
                star[0] += WIDTH + 6f;
            }

            shapes.setColor(STAR_COLORS[layer]);
            shapes.circle(star[0], star[1], SIZES[layer], 8);
        }

        // Déplacement lent de la planète
        planetX -= 6f * dt;

        if (planetX < -90f) {
            planetX = WIDTH + 90f;
        }

        shapes.setColor(PLANET_DARK);
        shapes.circle(planetX, 125, 85, 48);

        shapes.setColor(PLANET_LIGHT);
        shapes.circle(planetX - 15, 140, 62, 48);

        shapes.end();
    }
}