package io.github.goosegame.Items;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class InventorySlot {

    private final float WIDTH = 100f;
    private Item myItem;
    private final int index;

    public InventorySlot(int n_index) {
        index = n_index;
    }

    public void drawSlot(ShapeRenderer shapeRenderer) {
        float x = 0;

        x = WIDTH * (index - 1) ;

        shapeRenderer.setColor(0, 0, 0, 1);
        shapeRenderer.rect(x, 0, WIDTH, WIDTH);
    }

    public void drawIcon(SpriteBatch spriteBatch) {
        float x = WIDTH * (index - 1);

        if (myItem != null) {
            // use width twice as we are drawing the texture to fit in our square invSlot
            spriteBatch.draw(myItem.getTexture(), x, 0, WIDTH, WIDTH);
        }
    }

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
