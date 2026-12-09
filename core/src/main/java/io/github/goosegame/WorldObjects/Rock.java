package io.github.goosegame.WorldObjects;

import com.badlogic.gdx.graphics.Texture;

import io.github.goosegame.GameScreen;
import io.github.goosegame.WorldObject;

public class Rock extends WorldObject {

    private int size;
    private static final float BASE_RADIUS = 14f;

    public Rock(Texture texture, float n_x, float n_y, float scale) {
        super(texture, n_x, n_y, BASE_RADIUS, scale, true);
    }

    public Rock(Texture texture, float scale) {
        super(texture,
            GameScreen.WORLD_CENTRE_X,
            GameScreen.WORLD_CENTRE_Y,
            BASE_RADIUS, scale,
            true);
    }

}
