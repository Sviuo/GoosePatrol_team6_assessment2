package io.github.goosegame.WorldObjects;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Shape2D;
import com.badlogic.gdx.math.Circle;

import io.github.goosegame.GameScreen;
import io.github.goosegame.WorldObject;

public class Tree extends WorldObject {

    private int size;
    private static float hitbox_radius = 14f;

    /**
     * Tree object
     * @param texture tree texture
     * @param n_x x pos
     * @param n_y y pos
     * @param scale scales tree - scales hitbox too
     */
    public Tree(Texture texture, float n_x, float n_y, float scale) {
        super(texture, n_x, n_y, hitbox_radius, scale, true);
    }

    /**
     * Creates tree at (0,0)
     * @param texture tree texture
     * @param scale scales tree - scales hitbox too
     */
    public Tree(Texture texture, float scale) {
        super(texture,
            GameScreen.WORLD_CENTRE_X,
            GameScreen.WORLD_CENTRE_Y,
            hitbox_radius, scale,
            true);
    }
}
