package io.github.goosegame.Items;

import io.github.goosegame.Item;
import io.github.goosegame.Player;
import io.github.goosegame.Goose;
import com.badlogic.gdx.utils.Array;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;


public class Megaphone extends Item {

    private float radius = 150;
    private float displayRadius = 0;
    private static float SCALE = 0.5f;
    private float megaphoneDuration = 2f;


    public Megaphone(Texture texture, float n_x, float n_y) {
        super(texture, n_x, n_y, SCALE);
        radius *= SCALE;
    }

    /*
    When megaphone is used, loops through all geese and if in a certain radius, stun them for  5 seconds duration.*/
    @Override
    public void useItem(Player player, Array<Goose> geese) {
        System.out.println("Megaphone used!");

        player.addItemUsed();

        state = 2;

        x = player.getCentreX();
        y = player.getCentreY();

        placedX = x;
        placedY = y;

        invSlot.clearItem();
    }

    @Override
    public void update(float delta, Array<Goose> geese, Player player) {
        if (state == 2) {
            for (Goose goose : geese) {
                if (goose.distanceFromPlayer(player) < radius) {
                    goose.scare(3);
                    goose.targetedItem = this;
                }
            }
        }
    }

    /*
        Megaphone persistent effect is drawing the radius of effect, and a visual circle representing a sound wave.
        Draws a gradually increasing white circle, and a static red circle.
         */
    public void drawPlaced(Array<Goose> geese, ShapeRenderer shapeRenderer,float delta) {
        if (state == 2) {
            shapeRenderer.setColor(1, 1, 1, 1);

            displayRadius += (radius * delta)/megaphoneDuration;

            shapeRenderer.circle(x, y, displayRadius);

            shapeRenderer.setColor(1, 0, 0, 1);
            shapeRenderer.circle(x, y, radius);

            for (Goose goose : geese) {
                if (distFromGoose(goose) < radius) {
                    goose.targetedItem = this;
                }
            }

            if (displayRadius > radius) {
                state = -1;
            }
        }
    }

}
