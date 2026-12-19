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

import com.badlogic.gdx.graphics.Texture;
import io.github.goosegame.Util.Body;


public class Seeds extends Item {

    private static final float COOLDOWN = 6f;              // time between uses
    private static final float PICKUP_RADIUS = 30f;        // range of pickup hitbox
    private static float DURATION = 6f;                    // items usage duration in seconds
    private float BASE_RADIUS = 200;                       // Base radius
    private static final float SCALE = 0.6f;               // Scale - scales radius and texture

    private final float radius = BASE_RADIUS * SCALE;      // scaled radius
    private final ObjectTable objectTable;                 // objectTable for easy lookup
    private final TextureRegion openSeeds;                 // alternate texture
    private final Array<Body> near = new Array<>();        // array containing all bodies in range of seeds

    public Seeds(float n_x, float n_y, Player player, Inventory inventory, ObjectTable objectTable, TextureRegion seedsTexture, TextureRegion openSeedsTexture) {
        super(DURATION, true, 4, n_x, n_y, PICKUP_RADIUS, COOLDOWN, SCALE, player, inventory);
        this.objectTable = objectTable;
        this.openSeeds = openSeedsTexture;
        setTexture(seedsTexture);
    }

    /**
     * Uses item. Sets position to the players position, changes texture, 'clears' item and changes state to 'placed'.
     */
    @Override
    public void useItem() {
        super.useItem();
        placedTexture = openSeeds;
    }

    /**
     * Updates itemDuration every render call and checks if the state needs changing
     * @param delta time since last render call
     */
    @Override
    public void update(float delta) {
        super.update(delta);

        if (onFloor && objectTable != null) {
            objectTable.getNearby(getPlacedX(), getPlacedY(), radius, near);

            float radiusSq = radius * radius;
            for (Body body : near) {
                if (body instanceof Goose goose) {
                    if (Vector2.dst2(getPlacedX(), getPlacedY(), goose.getCentreX(), goose.getCentreY()) <= radiusSq) {
                        goose.targetedItem = this;
                    }
                }
            }
        }
    }

    /**
     * draws a special effect for when placed - Draws circle to show effect radius
     *
     * @param delta         time since last render call
     * @param shapeRenderer shape renderer batch
     */
    public void drawPlacedEffect(ShapeRenderer shapeRenderer, float delta) {
        if (Main.DEBUG && onFloor) {
            shapeRenderer.setColor(1, 0, 0, 1);
            shapeRenderer.circle(x, y, radius, 32);
        }
    }
}


