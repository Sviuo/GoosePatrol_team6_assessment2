package io.github.goosegame.Items;

import io.github.goosegame.Entity;
import io.github.goosegame.GameScreen;
import io.github.goosegame.Item;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Entities.Goose;
import com.badlogic.gdx.utils.Array;

import com.badlogic.gdx.graphics.Texture;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;


public class Megaphone extends Item {

    private float radius = 250;                          // Base Area of affect radius - gets scaled
    private float displayRadius;                         // white circle signifying time left on megaphone
    private static final float SCALE = 0.5f;             // scale - scales radius and texture
    private final float PLACED_DURATION = 2f;            // duration of placed megaphone
    private final float SCARE_TIME = 2.25f;              // time goose is scared for


    public Megaphone(Texture texture, float n_x, float n_y) {
        super(texture, n_x, n_y, SCALE);
        radius *= SCALE;
    }

    /*
    When megaphone is used, loops through all geese and if in a certain radius, stun them for  5 seconds duration.*/
    @Override
    public void useItem(Player player, Array<Goose> geese) {
        displayRadius = 0;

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
        if (displayRadius > radius) {
            state = -1;
        }

        if (state == 2) {
            displayRadius += (radius * delta)/PLACED_DURATION;
            Array<Entity> near = new Array<>();
            GameScreen.entityTable.getNearby(getPlacedX(), getPlacedY(), radius, near);

            for (Entity entity : near) {
                if (entity instanceof Goose goose) {
                    if (distFromGoose(goose) < radius) {
                        if (goose.targetedItem != this)
                            goose.scare(2.25f);
                        goose.targetedItem = this;
                    }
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
            shapeRenderer.circle(x, y, displayRadius);

            shapeRenderer.setColor(1, 0, 0, 1);
            shapeRenderer.circle(x, y, radius);
        }
    }
}
