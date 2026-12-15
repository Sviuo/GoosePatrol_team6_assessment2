package io.github.goosegame.Items;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.goosegame.Entities.Entity;
import io.github.goosegame.Screens.GameScreen;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Entities.Goose;
import com.badlogic.gdx.utils.Array;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;


public class Seeds extends Item {

    private static final float pickupRange = 30f;        // range of pickup hitbox
    private final BitmapFont font = new BitmapFont();   // font for drawing text timer underneath seed bag
    private float itemDuration = 10;                    // items usage duration in seconds
    private float radius = 250;                         // Base radius
    private static final float SCALE = 0.5f;            // Scale - scales radius and texture
    private final TextureRegion seeds = new TextureRegion(new Texture("Items/seeds.png"));
    private final TextureRegion openSeeds = new TextureRegion(new Texture("Items/openseeds.png"));

    public Seeds(float n_x, float n_y, Player player, Array<Goose> geese, Inventory inventory) {
        super(true, 4, n_x, n_y, SCALE, pickupRange, player, geese, inventory);
        setTexture(seeds);
        radius *= SCALE;
    }

    /**
     * Uses item. Sets position to the players position, changes texture, 'clears' item and changes state to 'placed'.
     */
    @Override
    public void useItem() {
        player.addItemUsed();

        state = 2;
        setTexture(openSeeds);

        x = player.getCentreX();
        y = player.getCentreY();
        placedX = x;
        placedY = y;

        inventory.removeItem(this, 1);
    }

    /**
     * draws a special effect for when placed - Draws circle to show effect radius
     *
     * @param delta         time since last render call
     * @param shapeRenderer shape renderer batch
     */
    public void drawPlacedEffect(ShapeRenderer shapeRenderer, float delta) {
        if (state == 2) {
            shapeRenderer.setColor(1, 0, 0, 1);
            shapeRenderer.circle(x, y, radius, 32);

            Array<Entity> near = new Array<>();
            GameScreen.entityTable.getNearby(getPlacedX(), getPlacedY(), radius, near);
            // iterates through nearby entities and sets this to targeted item for any geese in its radius
            for (Entity entity : near) {
                if (entity instanceof Goose goose) {
                    goose.targetedItem = this;
                }
            }
        }
    }


    /**
     * Draws item when dropped or placed and also draws text under the item
     *
     * @param spriteBatch draw batch
     */
    @Override
    public void drawItem(SpriteBatch spriteBatch) {
        // If item is not dropped / placed, don't draw.
        if (state < 1) {
            return;
        }
        spriteBatch.draw(texture, x - (SIZE / 2f), y - (SIZE / 2f), SIZE, SIZE);

        // draws duration timer under placed item
        if (state == 2) {
            font.draw(spriteBatch, String.valueOf(Math.round(itemDuration)), x, y - 20);
        }

    }

    /**
     * Updates itemDuration every render call and checks if the state needs changing
     * @param delta time since last render call
     */
    @Override
    public void update(float delta) {
        if (state == 2) {
            itemDuration -= delta;
        }
        if (itemDuration < 0 && state != -1) {
            state = -1;
        }
    }

}

