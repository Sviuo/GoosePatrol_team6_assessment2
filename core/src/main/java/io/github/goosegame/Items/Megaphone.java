package io.github.goosegame.Items;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.goosegame.Entities.Entity;
import io.github.goosegame.Screens.GameScreen;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Entities.Goose;
import com.badlogic.gdx.utils.Array;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;


public class Megaphone extends Item {

    private final static float pickUpRadius = 30f;       // range of pickup hitbox
    private float radius = 250;                          // Base Area of affect radius - gets scaled
    private float displayRadius;                         // white circle signifying time left on megaphone
    private static final float SCALE = 0.5f;             // scale - scales radius and texture
    private final float PLACED_DURATION = 2f;            // duration of placed megaphone
    private final float SCARE_TIME = 2.25f;              // time goose is scared for
    private final TextureRegion megaphoneTexture = new TextureRegion(new Texture("Items/megaphone.png"));



    public Megaphone(float n_x, float n_y, Player player, Array<Goose> geese, Inventory inventory) {
        super(true, 10,  n_x, n_y, pickUpRadius, SCALE, player, geese, inventory);
        setTexture(megaphoneTexture);
        radius *= SCALE;
    }

    /**
     * Uses item. Sets position to the players position, 'clears' item and changes state to 'placed'.
     */
    @Override
    public void useItem() {
        displayRadius = 0;

        player.addItemUsed();

        state = 2;

        x = player.getCentreX();
        y = player.getCentreY();

        placedX = x;
        placedY = y;

        inventory.removeItem(this, 1);
    }

    /**
     * Checks if item has finished being used. Checks for geese in radius and stuns them
     * @param delta time since last render call
     */
    @Override
    public void update(float delta) {
        if (displayRadius > radius) {
            state = -1;
        }

        if (state == 2) {
            // increment inner radius - 'sound wave'
            displayRadius += (radius * delta)/PLACED_DURATION;
            Array<Entity> near = new Array<>();
            GameScreen.entityTable.getNearby(getPlacedX(), getPlacedY(), radius, near);

            // iterates through nearby entities and 'scares' any geese in its radius
            for (Entity entity : near) {
                if (entity instanceof Goose goose) {
                    if (goose.targetedItem != this)
                        goose.scare(2.25f);
                    goose.targetedItem = this;
                }
            }
        }
    }

    /**
     * Drawn when being placed on the ground needs a special draw effect of some kind
     * @param shapeRenderer shape renderer batch
     * @param delta time since last render call
     */
    public void drawPlacedEffect(ShapeRenderer shapeRenderer, float delta) {
        if (state == 2) {
            shapeRenderer.setColor(1, 1, 1, 1);
            shapeRenderer.circle(x, y, displayRadius);

            shapeRenderer.setColor(1, 0, 0, 1);
            shapeRenderer.circle(x, y, radius);
        }
    }

}
