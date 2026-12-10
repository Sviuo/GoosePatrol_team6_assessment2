package io.github.goosegame.Items;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;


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
    protected float x;                      // x pos
    protected float y;                      // y pos
    protected float placedX;            // returns pos X of placed item if placed
    protected float placedY;            // return pos Y of placed item if placed

    public final float SCALE;               // scale of the placed megaphone
    protected InventorySlot invSlot;  // slot connected to item
    protected float size = 50;        // size of texture
    protected Texture texture;        // texture of item
    protected int state = 1;          // state of item


    public Item(Texture texture, float n_x, float n_y, float SCALE) {
        x = n_x;
        y = n_y;
        this.SCALE = SCALE;
        this.texture = texture;
        size *= SCALE;
    }

    public void drawItem(SpriteBatch spriteBatch) {
        // If item is not dropped / placed, don't draw.
        if (state < 1) {
            return;
        }
        spriteBatch.draw(texture, x - (size / 2), y - (size / 2), size, size);
    }
    public void drawIcon(SpriteBatch batch) {
        this.invSlot.drawIcon(batch);
    }

    public double distFromPlayer(Player player) {
        float x_distance = player.getCentreX() - x;
        float y_distance = player.getCentreY() - y;

        return Math.sqrt(x_distance*x_distance + y_distance*y_distance);
    }

    public double distFromGoose(Goose goose) {
        float x_distance = goose.getCentreX() - x;
        float y_distance = goose.getCentreY() - y;

        return Math.sqrt(x_distance*x_distance + y_distance*y_distance);
    }

    // --- abstract methods --- //
    public abstract void update(float delta, Array<Goose> geese, Player player);
    public abstract void drawPlaced(Array<Goose> geese, ShapeRenderer shapeRenderer,float delta);
    public abstract void useItem(Player player, Array<Goose> geese);

    // --- getters and setters --- //
    public float getX() {
        return x;
    }
    public float getY() {
        return y;
    }
    public int getState() {return state;}
    public Texture getTexture() {
        return texture;
    }
    public void setState(int n_state) {
        state = n_state;
    }
    public void setInventorySlot(InventorySlot n_invSlot) {
        invSlot = n_invSlot;
    }
    public float getPlacedX() {return placedX;}
    public float getPlacedY() {return placedY;}
}
