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

    public void setItem(Item n_item) {
        myItem = n_item;
    }

    public Item getItem() {
        return myItem;
    }


    public void clearItem() {
        myItem = null;
    }

    public void draw(SpriteBatch spriteBatch, ShapeRenderer shapeRenderer) {

        float x = 0;

        if (index == 1) {
            x = WIDTH * 0;
        }
        else if (index == 2) {
            x = WIDTH * 2;
        }
        else if (index == 3) {
            x = WIDTH * 4;
        }


        shapeRenderer.setColor(0, 0, 0, 1);
        shapeRenderer.rect(x, 0, WIDTH, WIDTH);

        if (myItem != null) {
            spriteBatch.draw(myItem.getTexture(), x, 0, WIDTH, WIDTH);
        }





    }
}
