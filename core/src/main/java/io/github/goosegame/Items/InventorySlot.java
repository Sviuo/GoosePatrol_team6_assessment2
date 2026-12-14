package io.github.goosegame.Items;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.goosegame.Screens.GameScreen;

/**
 * Expresses the UI part of the Item class
 */
public class InventorySlot {

    private float x;
    private float y;

    private final float WIDTH = 100f;   // Width of item slot in inventory
    private Item myItem;                                        // The item that this is part of
    private final int index;                                    // Inventory slot number - index from 1
    private final float BORDER = 15f;

    /**
     * @param n_index slot number
     */
    public InventorySlot(int n_index) {
        index = n_index;
        x = (WIDTH * ((index - 1)) + ((index-1) * BORDER)) + BORDER;
        y = BORDER;
    }

    /**
     * draws the slot inventory slot on the UI
     * @param shapeRenderer shape renderer batch
     */
    public void drawSlot(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(20, 20, 20, 0.2f);
        shapeRenderer.rect(x, y, WIDTH, WIDTH);
    }

    /**
     * draws the 'icon'-texture associated with attached item
     * @param spriteBatch draw batch
     */
    public void drawIcon(SpriteBatch spriteBatch) {
        if (myItem != null) {
            //noinspection SuspiciousNameCombination -- its a square
            spriteBatch.draw(myItem.getTexture(), x, y, WIDTH, WIDTH);
        }
    }

    // sets linked item
    public void setItem(Item n_item) {
        myItem = n_item;
    }

    public Item getItem() {
        return myItem;
    }

    public void clearItem() {
        myItem = null;
    }

    public float getX() {
        return  x;
    }
    public float getY() {
        return y;
    }
}
