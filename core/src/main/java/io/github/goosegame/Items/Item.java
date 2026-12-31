package io.github.goosegame.Items;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Circle;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Util.Body;

/*

Template class for every implemented item.

Must have an x and y position for when used
Must have an InventorySlot to be in

States:
-1 - used and destroyed
0 - in inventory
1 - dropped and available
2 - placed, can not pick up
*/

public abstract class Item {
    // --- attributes --- //
    protected final String name;            // name of the item - used for UI mostly
    protected final float SCALE;            // scale of the placed item
    protected float DURATION;               // time the item lasts when placed
    protected float COOLDOWN;               // time between uses
    protected float cooldown;               // current cooldown timer
    protected final int MAX_AMOUNT;         // Max amount allowed
    protected final float SIZE = 50;        // Base size of item used for drawing on map - scales
    protected float PICKUP_RADIUS;          // pickup radius of item when on map
    protected float x;                      // x pos - used when on the map
    protected float y;                      // y pos - used when on the map
    protected float placedX;                // x pos of placed item if placed
    protected float placedY;                // y pos of placed item if placed
    protected float size;                   // Scaled size
    protected final boolean stacks;         // Enables or disables inventory stacking
    protected int amount;                   // current amount of item
    protected float timeLeft = 0f;          // current time left on item


    // --- objects --- //
    protected Circle hitbox;                     // pickup hitbox
    protected TextureRegion texture;             // inventory icon texture
    protected TextureRegion placedTexture;       // optional alternate texture for when item is placed

    // --- local references --- //
    protected final Player player;               // local reference to player
    protected Inventory inventory;               // local reference to inventory

    // --- states --- //
    protected boolean justFinished;              // item just finished - resets on next update
    protected boolean inInventory;               // item is in inventory
    protected boolean onFloor;                   // item is on the floor


    public Item(String name, float DURATION, boolean stackingAllowed, int MAX_AMOUNT, float n_x, float n_y, float PICKUP_RADIUS, float COOLDOWN, float PLACED_SCALE, Player player, Inventory inventory) {
        x = n_x;
        y = n_y;

        this.name = name;
        this.DURATION = DURATION;
        this.COOLDOWN = COOLDOWN;
        this.PICKUP_RADIUS = PICKUP_RADIUS;
        this.inventory = inventory;
        this.MAX_AMOUNT = MAX_AMOUNT;
        this.SCALE = PLACED_SCALE;
        this.player = player;

        hitbox = new Circle(x, y, PICKUP_RADIUS);
        size = SIZE * PLACED_SCALE;
        stacks = stackingAllowed;
        cooldown = 0f;
    }

    /**
     * Should be called to update item.
     * Default method checks all default timers and also updates onFloor state.
     * @param delta time since last render call
     */
    public void update(float delta){
        // resets flag
        if (justFinished) justFinished = false;

        // sets flag if time only just reached 0
        if (timeLeft > 0) {
            timeLeft -= delta;
            if (timeLeft <= 0) justFinished = true;
        }
        if (cooldown > 0) cooldown -= delta;
        if (timeLeft <= 0) onFloor = false;

    }

    /**
     * Should be called to use an item.
     * Default method removes 1 copy from inventory, sets a placedX Y pos -
     * in the event of amount being <= 0, removes item completely from inventory.
     */
    public void useItem(){
        if (cooldown > 0 || amount <= 0 ) return;
        onFloor = true;
        cooldown = COOLDOWN;
        timeLeft = DURATION;

        if (inventory != null)
            inventory.removeItem(this, 1);
        if (player != null) {
            x = player.getCentreX();
            y = player.getCentreY();
        }

        placedX = x;
        placedY = y;

        if (amount <= 0) inInventory = false;
    }

    /**
     * Draws when the item is dropped / placed
     * @param spriteBatch draw batch
     */
    public void drawItem(SpriteBatch spriteBatch) {
        // If a placedTexture is given it is used, otherwise fallback onto default icon texture
        TextureRegion drawn = placedTexture != null ? placedTexture : texture;
        if (onFloor && drawn != null) {
            spriteBatch.draw(drawn, placedX - (size / 2f), placedY - (size / 2f), size, size);
        }
    }


    /**
     * Gets the items distance from a Body
     * @param body distance from this body
     * @return distance
     */
    public double distFrom(Body body) {
        float x_distance = body.getCentreX() - x;
        float y_distance = body.getCentreY() - y;

        return Math.sqrt(x_distance*x_distance + y_distance*y_distance);
    }

    @Override
    public String toString() {
        return name;
    }


    // --- abstract methods --- //
    public abstract int getScore();                                                    // used to obtain the score of a used item - calculated by whatever metric judges that an item was used well.
    public abstract void drawPlacedEffect(ShapeRenderer shapeRenderer, float delta);   // used when an item should have some drawn effect when placed
    public abstract Item copy();

    // --- getters and setters --- //
    public float getPlacedX() { return placedX; }
    public float getPlacedY() { return placedY; }
    public float getX() { return x; }
    public float getY() { return y; }
    public int getMAX_AMOUNT() { return MAX_AMOUNT; }
    public float getPICKUP_RADIUS() { return PICKUP_RADIUS; }
    public int getAmount() { return amount; }
    public void setAmount(int newAmount) { amount = newAmount; }
    public boolean isStackable() { return stacks; }
    public boolean isOnFloor() { return onFloor; }
    public boolean isInInventory() { return inInventory; }
    public TextureRegion getTexture() { return texture; }
    public void setTexture(TextureRegion new_texture) { texture = new_texture; }
    public void setPlacedTexture (TextureRegion placedTexture) {this.placedTexture = placedTexture; }
    public float getCooldown() {return cooldown; }
    public float getMaxCooldown() {return COOLDOWN; }
    public float getRatioCooldown() {
        if (cooldown == 0 || COOLDOWN == 0) return 0;
        return cooldown/COOLDOWN;
    }
}
