package com.view;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Affiche une image de décor fixe ou la fait défiler horizontalement. */
public final class ScrollingBackground {

    private static final float WIDTH = 960f;
    private static final float HEIGHT = 600f;
    private static final float SPEED = 45f;

    private final Texture texture;
    private final float imageWidth;
    private final float imageHeight;
    private final float imageY;
    private float offset;

    public ScrollingBackground(FileHandle image) {
        texture = new Texture(image);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        // Remplit la fenêtre sans déformer l'image.
        float scale = Math.max(WIDTH / texture.getWidth(), HEIGHT / texture.getHeight());
        imageWidth = texture.getWidth() * scale;
        imageHeight = texture.getHeight() * scale;
        imageY = (HEIGHT - imageHeight) / 2f;
    }

    /** Le SpriteBatch est déjà ouvert par GameRenderer. dt = 0 fige le décor. */
    public void render(SpriteBatch batch, float dt) {
        offset = advanceOffset(offset, dt, imageWidth);

        // Deux copies contiguës, alternées en miroir : les bords se raccordent.
        // On réutilise toujours la même texture, sans recréer d'image par frame.
        int tile = (int) (offset / imageWidth);
        float x = -(offset - tile * imageWidth);
        for (int i = 0; i < 2; i++) {
            boolean flip = ((tile + i) % 2) != 0;
            batch.draw(texture, x + i * imageWidth, imageY, imageWidth, imageHeight,
                    0, 0, texture.getWidth(), texture.getHeight(), flip, false);
        }
    }

    static float advanceOffset(float current, float dt, float width) {
        return (current + SPEED * Math.max(0f, Math.min(dt, 0.1f))) % (2f * width);
    }

    public void reset() {
        offset = 0f;
    }

    public void dispose() {
        texture.dispose();
    }
}
