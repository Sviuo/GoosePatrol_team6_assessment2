package io.github.goosegame;

import com.badlogic.gdx.Gdx;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class InventorySlot {

    private float WIDTH = 150f;
    private Item myItem;
    private int index;

    public InventorySlot(int n_index) {
        index = n_index;
    }

    public void draw(SpriteBatch spriteBatch, ShapeRenderer shapeRenderer) {
        float x = 0;

        x = WIDTH * (index - 1) ;

        shapeRenderer.setColor(0, 0, 0, 1);
        shapeRenderer.rect(x, 0, WIDTH, WIDTH);

        if (myItem != null) {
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
