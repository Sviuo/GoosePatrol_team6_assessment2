package io.github.goosegame.Items;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Expresses the UI part of the Item class
 */
public class InventorySlot {

    private final float WIDTH = 100f;   // Width of item slot in inventory
    private Item myItem;                // The item that this is part of
    private final int index;            // Inventory slot number - index from 1

    /**
     * @param n_index slot number
     */
    public InventorySlot(int n_index) {
        index = n_index;
    }

    /**
     * draws the slot inventory slot on the UI
     * @param shapeRenderer shape renderer batch
     */
    public void drawSlot(ShapeRenderer shapeRenderer) {
        float x = 0;

        x = WIDTH * (index - 1) ;

        shapeRenderer.setColor(0, 0, 0, 1);
        shapeRenderer.rect(x, 0, WIDTH, WIDTH);
    }

    /**
     * draws the 'icon'-texture associated with attached item
     * @param spriteBatch draw batch
     */
    public void drawIcon(SpriteBatch spriteBatch) {
        float x = WIDTH * (index - 1);
        if (myItem != null) {
            //noinspection SuspiciousNameCombination -- its a square
            spriteBatch.draw(myItem.getTexture(), x, 0, WIDTH, WIDTH);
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
}
