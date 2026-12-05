package io.github.goosegame.WorldObjects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Shape2D;
import com.badlogic.gdx.math.Circle;

import io.github.goosegame.WorldObject;

public class Tree extends WorldObject {

    private int size;
    private static float hitbox_radius = 15f;

    public Tree(Texture texture, float n_x, float n_y, float scale) {
        super(texture, n_x, n_y, hitbox_radius, scale, true);
    }
}
