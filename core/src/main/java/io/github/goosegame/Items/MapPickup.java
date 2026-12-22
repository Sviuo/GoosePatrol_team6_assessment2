package io.github.goosegame.Items;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Util.Body;

/**
 * Represents a collectible item sitting on the map before it enters the player's inventory.
 * Extends Body to reuse functionality
 */
public class MapPickup extends Body {
    // Constants
    private static final float BOB_SPEED = 3f;          // speed of bobing effect
    private static final float BOB_HEIGHT = 2f;         // height of bobing effect

    // Pickup Attributes
    private final Item item;                            // related item that will be picked up
    private final float drawSize;                       // size of drawn texture
    private int amount;                                 // amount received on pickup

    // Bob attributes
    private float bobTimer;                             // keeps a running timer of game (accounts for pausing)
    private float bobOffset;                            // where the bob should be at a point in time - calculated via sin function and bobTimer

    // State flag
    private boolean justPickedUp = false;               // true for 1 update call and is reset
    private boolean pickedUpAll = false;                // true when amount <= 0 - should always be 0 or more but there as just a precaution

    /**
     * @param x            world center x position
     * @param y            world center y position
     * @param pickupRadius radius within which the player collects this pickup
     * @param drawSize     world width and height used when drawing the icon
     * @param amount       number of copies granted on pickup (keep 1 for non-stackable items)
     * @param item         the Item instance to add to Inventory on pickup
     */
    public MapPickup(float x, float y, float pickupRadius, float drawSize, int amount, Item item) {
        super(x, y, pickupRadius, 1f);
        if (pickupRadius <= 0f || drawSize <= 0f || amount <= 0) {
            throw new IllegalArgumentException("pickupRadius, drawSize, and amount must be positive");
        }
        if (item == null) {
            throw new IllegalArgumentException("item cannot be null");
        }
        this.item = item;
        this.drawSize = drawSize;
        this.amount = amount;
        setDrawnTexture(item.getTexture());
    }

    @Override
    public void update(float delta) {
        // creates floating effect
        bobTimer += delta;
        bobOffset = MathUtils.sin(bobTimer * BOB_SPEED) * BOB_HEIGHT;
        if (justPickedUp) justPickedUp = false; // resets pickup - is set to true just after this in PickupManager
    }

    /**
     * Attempts pickup by player
     * @param player the player attempting pickup
     * @param inventory the inventory the item will go on success
     * @return true on success
     */
    public boolean tryCollect(Player player, Inventory inventory) {
        if (player == null || inventory == null || !overlaps(player)) {
            return false;
        }

        // set status flag if not all items were picked up to send a warning to the player
        // and sets justPickedUp for 1 render call
        int accepted = inventory.addItem(item, amount);
        amount -= accepted;
        if (amount <= 0) pickedUpAll = true;
        justPickedUp = true;
        return true;
    }

    /**
     * Draws the item texture with a floating/bobing effect
     * @param batch current draw batch
     */
    @Override
    public void draw(SpriteBatch batch) {
        if (drawnTexture != null && amount > 0) {
            batch.draw(drawnTexture,
                hitbox.x - (drawSize / 2f),
                hitbox.y - (drawSize / 2f) + bobOffset,
                drawSize, drawSize);
        }

    }

    @Override
    public void drawHitbox(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(0f, 1f, 0.5f, 1f);
        shapeRenderer.circle(hitbox.x, hitbox.y, hitbox_radius, 16);
    }

    @Override
    public float getWidth() {
        return drawSize;
    }

    @Override
    public float getHeight() {
        return drawSize;
    }

    public int getAmount() {
        return amount;
    }

    public float getDrawSize() {
        return drawSize;
    }

    public Item getItem() {
        return item;
    }

    public boolean isCollected() {
        return amount <= 0;
    }

    public boolean pickedUpAll() {return pickedUpAll;}

    public boolean justPickedUp() {return justPickedUp;}
}

