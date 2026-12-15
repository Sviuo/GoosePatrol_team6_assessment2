package io.github.goosegame.Items;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.goosegame.Entities.Entity;
import io.github.goosegame.Main;
import io.github.goosegame.Screens.GameScreen;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Entities.Goose;
import com.badlogic.gdx.utils.Array;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;


public class Megaphone extends Item {

    private static final float SCALE = 0.6f;              // scale - scales radius and texture
    private static final float DURATION = 2f;             // duration of placed megaphone
    private static final float COOLDOWN = 6f;             // cooldown in seconds
    private final static float PICKUP_RADIUS = 30f;       // range of pickup hitbox
    private static float RADIUS = 200;                    // Base Area of affect radius - gets scaled
    private final float SCARE_TIME = 2.25f;               // time goose is scared for
    float displayRadius = 0f;                             // shows the moving blast for megaphone zone


    private final TextureRegion megaphoneTexture = new TextureRegion(new Texture("Items/megaphone.png"));


    public Megaphone(float n_x, float n_y, Player player, Array<Goose> geese, Inventory inventory) {
        super(DURATION, true, 10,  n_x, n_y, PICKUP_RADIUS, COOLDOWN, SCALE, player, geese, inventory);
        setTexture(megaphoneTexture);
        RADIUS *= SCALE;
        inInventory = true;
    }

    /**
     * Uses item. Sets position to the players position, 'clears' item and changes state to 'placed'.
     */
    @Override
    public void useItem() {
        super.useItem();
    }

    /**
     * Checks if item has finished being used. Checks for geese in radius and stuns them
     * @param delta time since last render call
     */
    @Override
    public void update(float delta) {
        super.update(delta);

        if (onFloor) {
            // increment inner radius - 'sound wave'
            displayRadius = (RADIUS * (DURATION - timeLeft)/DURATION);
            Array<Entity> near = new Array<>();
            GameScreen.entityTable.getNearby(getPlacedX(), getPlacedY(), RADIUS, near);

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
        if (onFloor) {
            shapeRenderer.setColor(1, 1, 1, 1);
            shapeRenderer.circle(x, y, displayRadius);

            if (Main.DEBUG) {
                shapeRenderer.setColor(1, 0, 0, 1);
                shapeRenderer.circle(x, y, RADIUS);
            }
        }
    }

}
