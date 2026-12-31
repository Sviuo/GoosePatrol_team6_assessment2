package io.github.goosegame.Items;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Util.Body;
import io.github.goosegame.Util.ObjectTable;

/**
 * Teleports the player to where the current position of the users mouse is on screen.
 */
public class Teleporter extends Item{

    private TextureRegion teleporterTexture;

    private final ObjectTable objectTable;                 // local reference to objectTable
    private final Array<Body> nearby;                      // bodies near to the projectile

    private static final int MAX_AMOUNT = 5;               // Max amount the player can hold of this item
    private static final float COOLDOWN = 5f;              // time between uses
    private static final float PICKUP_RADIUS = 30f;        // range of pickup hitbox
    private static final float SCALE = 0.6f;               // Scale - scales radius and texture

    public Teleporter(float n_x, float n_y, Player player, Inventory inventory, ObjectTable objectTable, TextureRegion teleporterTexture) {
        super("Teleporter", 0f, true, MAX_AMOUNT, n_x, n_y, PICKUP_RADIUS, COOLDOWN, SCALE, player, inventory);
        this.teleporterTexture = teleporterTexture;
        this.objectTable = objectTable;
        nearby = new Array<>();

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
