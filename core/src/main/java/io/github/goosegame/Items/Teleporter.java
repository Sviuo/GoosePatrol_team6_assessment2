package io.github.goosegame.Items;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.goosegame.Entities.Player;

/**
 * Teleports the player to where the current position of the users mouse is on screen.
 */
public class Teleporter extends Item{

    private TextureRegion teleporterTexture;

    private static final int MAX_AMOUNT = 5;               // Max amount the player can hold of this item
    private static final float COOLDOWN = 5f;              // time between uses
    private static final float PICKUP_RADIUS = 30f;        // range of pickup hitbox
    private static final float SCALE = 0.6f;               // Scale - scales radius and texture

    public Teleporter(String name, float n_x, float n_y,  Player player, Inventory inventory, TextureRegion teleporterTexture) {
        super(name, 0f, true, MAX_AMOUNT, n_x, n_y, PICKUP_RADIUS, COOLDOWN, SCALE, player, inventory);
        this.teleporterTexture = teleporterTexture;

        setTexture(teleporterTexture);
    }
    @Override
    public void update(float delta) {
        super.update(delta);
    }

    @Override
    public void useItem() {
        super.useItem();
    }

    @Override
    public void drawItem(SpriteBatch spriteBatch) {
        super.drawItem(spriteBatch);
    }

    @Override
    public int getScore() {
        return 0;
    }

    @Override
    public void drawPlacedEffect(ShapeRenderer shapeRenderer, float delta) {

    }

    @Override
    public Item copy() {
        return null;
    }
}
