package io.github.goosegame.Entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Items.InventorySlot;
import io.github.goosegame.Items.Item;
import io.github.goosegame.Screens.GameScreen;
import io.github.goosegame.Util.ObjectOperations;
import io.github.goosegame.Util.TiledOperations;
import io.github.goosegame.WorldObjects.WorldObject;

public class Player extends Entity {

    private int itemsUsed;

    private final Array<Item> items;
    private final Array<InventorySlot> invSlots;

    private static final float BASE_RADIUS = 280f;       // base radius - is scaled by constructor
    private static final float SLOWED_MULTI = 0.7f;      // slowness multiplier
    private static final float SPEED = 120f;             // base speed

    private float speed;       // current speed

    // --- Constructors --- //
    /**
     * Player object
     * @param texture texture of player object
     * @param startX x pos
     * @param startY y pos
     * @param scale scale of player - scales hitbox too
     */
    public Player(Texture texture, float startX, float startY, float scale, Array<Goose> geese, Array<WorldObject> worldObjects, Array<Item> allItems, Array<InventorySlot> slots) {
        super(texture, startX, startY, BASE_RADIUS, scale, null, geese, worldObjects);
        items = allItems;
        invSlots = slots;
        speed = SPEED;
    }

    /**
     * Default start pos is (0,0)
     * @param texture texture of player object
     * @param scale scale of player - scales hitbox too
     */
    public Player(Texture texture, float scale, Array<Goose> geese, Array<WorldObject> worldObjects, Array<Item> allItems, Array<InventorySlot> slots) {
        super(texture, 0, 0, BASE_RADIUS, scale, null, geese, worldObjects);
        items = allItems;
        invSlots = slots;
        speed = SPEED;
    }

    // --- Methods --- //
    public void update(float delta) {
        speed = SPEED; // reset speed

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            tryPickupItems();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) {
            if (invSlots.get(0).getItem() == null) {
                return;
            }
            invSlots.get(0).getItem().useItem(this, geese);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) {
            if (invSlots.get(1).getItem() == null) {
                return;
            }
            invSlots.get(1).getItem().useItem(this, geese);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) {
            if (invSlots.get(2).getItem() == null) {
                return;
            }
            invSlots.get(2).getItem().useItem(this, geese);
        }

        // updates velocity based on arrow keys. Doesn't increase velocity when at world boundary.
        velocity.set(0,0);
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            if (getCentreX()-(getWidth()/2f) > 0) velocity.x -= 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            if (getCentreX()+(getWidth()/2f) < GameScreen.WORLD_WIDTH) velocity.x += 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
            if (getCentreY()+(getHeight()/2f) < GameScreen.WORLD_HEIGHT) velocity.y += 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            if (getCentreY()-(getHeight()/2f) > 0) velocity.y -= 1;
        }

        velocity.nor();
        // only triggers when player is completely surrounded by water
        if (TiledOperations.propertyAppliesAbsolute(this, "water")) {
            speed *= SLOWED_MULTI;
        }

        hitbox.x += velocity.x * speed * delta;
        hitbox.y += velocity.y * speed * delta;

        // not many world objects so we just check all of them
        for (int i = 0; i < worldObjects.size; ++i) {
            if (this.overlaps(worldObjects.get(i)) && worldObjects.get(i).isCollidable()) ObjectOperations.separate(this, worldObjects.get(i), 1f);
        }

        clampToWorld();
    }

    public void addItemUsed() {
        itemsUsed += 1;
    }

    public int getItemUsedCount() {
        return itemsUsed;
    }

    private void tryPickupItems() {
        for (Item item : items) {
            if (!(item.distFromPlayer(this) < 60 && item.getState() == 1)) {
               continue;
            }
            for (InventorySlot invSlot : invSlots) {
                if (invSlot.getItem() == null) {
                    invSlot.setItem(item);
                    item.setState(0);
                    item.setInventorySlot(invSlot);
                    break;
                }
            }
        }
    }


}
