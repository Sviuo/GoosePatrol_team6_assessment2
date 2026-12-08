package io.github.goosegame.Items;

import io.github.goosegame.Item;
import io.github.goosegame.Player;
import io.github.goosegame.Goose;
import com.badlogic.gdx.utils.Array;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.security.SecureClassLoader;


public class Seeds extends Item {

    private BitmapFont font = new BitmapFont();

    private float health = 10;
    private float radius = 150;
    private static float SCALE = 0.5f;

    public Seeds(Texture texture, float n_x, float n_y) {
        super(texture, n_x, n_y, SCALE);
        radius *= SCALE;
    }

    @Override
    public void useItem(Player player, Array<Goose> geese) {
        System.out.println("Seeds used!");
        player.addItemUsed();

        state = 2;
        texture = new Texture("openseeds.png");

        x = player.getCentreX();
        y = player.getCentreY();
        placedX = x;
        placedY = y;

        invSlot.clearItem();
    }

    public void drawPlaced(Array<Goose> geese, ShapeRenderer shapeRenderer, float delta) {

        if (state == 2) {

            health -=  delta;

            shapeRenderer.setColor(1, 0, 0, 1);
            shapeRenderer.circle(x, y, radius, 32);

            for (Goose goose : geese) {
                if (distFromGoose(goose) < radius) {
                    goose.targetedItem = this;
                }
            }

            if (health < 0) {
                state = -1;
            }
        }

    }

    @Override
    public void drawItem(SpriteBatch spriteBatch) {
        // If item is not dropped / placed, don't draw.
        if (state < 1) {
            return;
        }

        spriteBatch.draw(texture, x - (size/2f), y - (size/2f), size, size);

        if (state == 2) {
            font.draw(spriteBatch, String.valueOf(Math.round(health)), x, y - 20);
        }

    }

    @Override
    public void update(float delta, Array<Goose> geese, Player player) {
        // not needed yet
    }
}
