package io.github.goosegame;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Util.ObjectOperations;

public class Player extends Entity {

    private int itemsUsed;
    private static float hitbox_radius = 280f;

    // --- Constructors --- //
    /**
     * Player object
     * @param texture texture of player object
     * @param startX x pos
     * @param startY y pos
     * @param scale scale of player - scales hitbox too
     */
    public Player(Texture texture, float startX, float startY, float scale) {
        super(texture, startX, startY, hitbox_radius, scale);
        this.speed = 120;
    }
    /**
     * Default start pos is (0,0)
     * @param texture texture of player object
     * @param scale scale of player - scales hitbox too
     */
    public Player(Texture texture, float scale) {
        super(texture, 0, 0, hitbox_radius, scale);
        this.speed = 120;
    }

    // --- Methods --- //
    public void addItemUsed() {
        itemsUsed += 1;
    }

    public int getItemUsedCount() {
        return itemsUsed;
    }


    private void tryPickupItem(Array<Item> items, Array<InventorySlot> invSlots) {
        for (Item item : items) {
                if (item.distFromPlayer(this) < 60 && item.state == 1) {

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

    public void update(float delta, Array<WorldObject> worldObjects, Array<Goose> geese, Array<Item> items, Array<InventorySlot> invSlots) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            tryPickupItem(items, invSlots);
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
            if (getCentreX()-getWidth()/2f > -GameScreen.WORLD_WIDTH/2f)velocity.x -= 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            if (getCentreX()+getWidth()/2f < GameScreen.WORLD_WIDTH/2f) velocity.x += 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
            if (getCentreY()+getHeight()/2f < GameScreen.WORLD_HEIGHT/2f) velocity.y += 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            if (getCentreY()-getHeight()/2f > -GameScreen.WORLD_HEIGHT/2f) velocity.y -= 1;
        }

        velocity.nor();
        hitbox.x += velocity.x * speed * delta;
        hitbox.y += velocity.y * speed * delta;

        for (int i = 0; i < worldObjects.size; ++i) {
            if (this.overlaps(worldObjects.get(i)) && worldObjects.get(i).isCollidable()) ObjectOperations.separate(this, worldObjects.get(i));
        }
    }
}
