package io.github.goosegame.Items;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import io.github.goosegame.Entities.Entity;
import io.github.goosegame.Entities.ObjectTable;
import io.github.goosegame.Main;
import io.github.goosegame.Screens.GameScreen;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Entities.Goose;
import com.badlogic.gdx.utils.Array;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.goosegame.Util.Body;


public class Megaphone extends Item {

    private static final float SCALE = 0.6f;              // scale - scales radius and texture
    private static final float DURATION = 2f;             // duration of placed megaphone
    private static final float COOLDOWN = 6f;             // cooldown in seconds
    private final static float PICKUP_RADIUS = 30f;       // range of pickup hitbox
    private static float BASE_RADIUS = 200;               // Base Area of affect radius - gets scaled
    private final float SCARE_TIME = 2.25f;               // time goose is scared for

    private final float radius = BASE_RADIUS * SCALE;
    private final ObjectTable objectTable;
    private final Array<Body> near = new Array<>();
    float displayRadius = 0f;


    public Megaphone(float n_x, float n_y, Player player, Inventory inventory, ObjectTable objectTable, TextureRegion megaphoneTexture) {
        super(DURATION, true, 10, n_x, n_y, PICKUP_RADIUS, COOLDOWN, SCALE, player, inventory);
        this.objectTable = objectTable;
        setTexture(megaphoneTexture);
        inInventory = true;
    }


    /**
     * Checks if item has finished being used. Checks for geese in radius and stuns them
     * @param delta time since last render call
     */
    @Override
    public void update(float delta) {
        super.update(delta);

        if (onFloor && objectTable != null) {
            displayRadius = radius * (DURATION - timeLeft) / DURATION;
            objectTable.getNearby(getPlacedX(), getPlacedY(), radius, near);

            float radiusSq = radius * radius;
            for (Body body : near) {
                if (body instanceof Goose goose) {
                    if (Vector2.dst2(getPlacedX(), getPlacedY(), goose.getCentreX(), goose.getCentreY()) <= radiusSq) {
                        if (goose.targetedItem != this) {
                            goose.scare(SCARE_TIME);
                        }
                        goose.targetedItem = this;
                    }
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
                shapeRenderer.circle(x, y, radius);
            }
        }
    }

}
