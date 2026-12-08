package io.github.goosegame.WorldObjects;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Shape2D;

import io.github.goosegame.GameScreen;
import io.github.goosegame.WorldObject;

public class Rock extends WorldObject {

    private int size;
    private static float hitbox_radius = 10f;

    public Rock(Texture texture, float n_x, float n_y, float scale) {
        super(texture, n_x, n_y, hitbox_radius, scale, true);
    }

    public Rock(Texture texture, float scale) {
        super(texture,
            GameScreen.WORLD_CENTRE_X,
            GameScreen.WORLD_CENTRE_Y,
            hitbox_radius, scale,
            true);
    }

}
