package io.github.goosegame.Items;

import io.github.goosegame.Entity;
import io.github.goosegame.GameScreen;
import io.github.goosegame.Item;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Entities.Goose;
import com.badlogic.gdx.utils.Array;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;


public class Seeds extends Item {

    private final BitmapFont font = new BitmapFont();

    private float health = 10;
    private float radius = 250;
    private static final float SCALE = 0.5f;

    public Seeds(Texture texture, float n_x, float n_y) {
        super(texture, n_x, n_y, SCALE);
        radius *= SCALE;
    }

    @Override
    public void useItem(Player player, Array<Goose> geese) {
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
            shapeRenderer.setColor(1, 0, 0, 1);
            shapeRenderer.circle(x, y, radius, 32);

            Array<Entity> near = new Array<>();
            GameScreen.entityTable.getNearby(getPlacedX(), getPlacedY(), radius, near);

            for (Entity entity : near) {
                if (entity instanceof Goose goose) {
                    if (distFromGoose(goose) < radius) {
                        goose.targetedItem = this;

                    }
                }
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
        if (state == 2)  {
            health -=  delta;
        }

        if (health < 0 && state != -1) {
            state = -1;
        }
    }
}
