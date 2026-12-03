package io.github.goosegame.WorldObjects;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Shape2D;

import io.github.goosegame.WorldObject;

public class Rock extends WorldObject {

    private int size;

    public Rock(Texture texture, float n_x, float n_y, int n_size) {
        super(texture, n_x, n_y, n_size, true);
    }

}
