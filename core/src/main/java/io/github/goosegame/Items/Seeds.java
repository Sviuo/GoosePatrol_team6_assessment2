package io.github.goosegame.Items;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.goosegame.Entities.Entity;
import io.github.goosegame.Main;
import io.github.goosegame.Screens.GameScreen;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Entities.Goose;
import com.badlogic.gdx.utils.Array;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;


public class Seeds extends Item {

    private static final float COOLDOWN = 6f;              // time between uses
    private static final float PICKUP_RADIUS = 30f;        // range of pickup hitbox
    private static float DURATION = 6f;                    // items usage duration in seconds
    private float RADIUS = 200;                            // Base radius
    private static final float SCALE = 0.6f;               // Scale - scales radius and texture


    private final TextureRegion seeds = new TextureRegion(new Texture("Items/seeds.png"));
    private final TextureRegion openSeeds = new TextureRegion(new Texture("Items/openseeds.png"));

    public Seeds(float n_x, float n_y, Player player, Array<Goose> geese, Inventory inventory) {
        super(DURATION, true, 4, n_x, n_y, PICKUP_RADIUS, COOLDOWN, SCALE, player, geese, inventory);
        setTexture(seeds);
        RADIUS *= SCALE;
    }

    /**
     * Uses item. Sets position to the players position, changes texture, 'clears' item and changes state to 'placed'.
     */
    @Override
    public void useItem() {
        super.useItem();
        setTexture(openSeeds);
    }

    /**
     * draws a special effect for when placed - Draws circle to show effect radius
     *
     * @param delta         time since last render call
     * @param shapeRenderer shape renderer batch
     */
    public void drawPlacedEffect(ShapeRenderer shapeRenderer, float delta) {
        if (onFloor) {
            if (Main.DEBUG) {
                shapeRenderer.setColor(1, 0, 0, 1);
                shapeRenderer.circle(x, y, RADIUS, 32);
            }

            Array<Entity> near = new Array<>();
            GameScreen.entityTable.getNearby(getPlacedX(), getPlacedY(), RADIUS, near);
            // iterates through nearby entities and sets this to targeted item for any geese in its radius
            for (Entity entity : near) {
                if (entity instanceof Goose goose) {
                    goose.targetedItem = this;
                }
            }
        }
    }


    /**
     * Updates itemDuration every render call and checks if the state needs changing
     * @param delta time since last render call
     */
    @Override
    public void update(float delta) {
        super.update(delta);
    }
}


