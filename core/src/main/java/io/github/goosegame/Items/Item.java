package io.github.goosegame.Items;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import io.github.goosegame.Animation.AnimationManager;
import io.github.goosegame.Animation.Animator;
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

public abstract class Item implements Disposable {
    // --- attributes --- //
    protected float x;                      // x pos - used when on the map
    protected float y;                      // y pos - used when on the map
    protected float placedX;                // x pos of placed item if placed
    protected float placedY;                // y pos of placed item if placed
    protected final float SCALE;            // scale of the placed item
    protected final float SIZE;             // scaled size of item
    protected float size = 50;              // Base size of item - assume the texture is square
    protected final boolean stacks;  // Enables or disables inventory stacking
    protected final int MAX_AMOUNT;

    // --- objects --- //
    protected InventorySlot invSlot;        // slot connected to item
    protected TextureRegion texture;        // texture of item
    protected AnimationManager animationManager = new AnimationManager();

    // --- local references --- //
    protected final Player player;          // local reference to player
    protected final Array<Goose> geese;     // local reference to geese

    // --- states --- //
    protected int state = 1;                // state of item


    public Item(boolean stackingAllowed, int MAX_AMOUNT, float n_x, float n_y, float SCALE, Player player, Array<Goose> geese) {
        x = n_x;
        y = n_y;

        stacks = stackingAllowed;
        this.MAX_AMOUNT = MAX_AMOUNT;
        this.SCALE = SCALE;
        this.player = player;
        this.geese = geese;

        SIZE = SCALE * size;
    }

    /**
     * Draws when the item is dropped / placed
     * @param spriteBatch draw batch
     */
    public void drawItem(SpriteBatch spriteBatch) {
        // If item is not dropped / placed, don't draw.
        if (state < 1) {
            return;
        }
        spriteBatch.draw(texture, x - (SIZE / 2), y - (SIZE / 2), SIZE, SIZE);
    }

    /**
     * Shortcut to draw items inventory icon
     * @param batch draw batch
     */
    public void drawIcon(SpriteBatch batch) {
        this.invSlot.drawIcon(batch);
    }

    /**
     * Gets the items distance from player
     * @param player distance from this player
     * @return distance
     */
    public double distFromPlayer(Player player) {
        float x_distance = player.getCentreX() - x;
        float y_distance = player.getCentreY() - y;

        return Math.sqrt(x_distance*x_distance + y_distance*y_distance);
    }

    /**
     * Gets the items distance from Goose
     * @param goose distance from this goose
     * @return distance
     */
    public double distFromGoose(Goose goose) {
        float x_distance = goose.getCentreX() - x;
        float y_distance = goose.getCentreY() - y;

        return Math.sqrt(x_distance*x_distance + y_distance*y_distance);
    }

    // --- abstract methods --- //
    public abstract void update(float delta);                                          // used when something about the item requires time based updates
    public abstract void drawPlacedEffect(ShapeRenderer shapeRenderer, float delta);   // used when an item should have some drawn effect when placed
    public abstract void useItem();                                                    // called when item has been triggered


    // --- getters and setters --- //
    public float getPlacedX() {return placedX;}
    public float getPlacedY() {return placedY;}
    public float getX() {
        return x;
    }
    public float getY() {
        return y;
    }
    public int getState() {return state;}
    public int getMAX_AMOUNT() {return MAX_AMOUNT;}
    public boolean isStackable() {return stacks;}
    public TextureRegion getTexture() {
        return texture;
    }
    public void setState(int n_state) {
        state = n_state;
    }
    public void setInventorySlot(InventorySlot n_invSlot) {
        invSlot = n_invSlot;
    }
    public void setTexture(TextureRegion new_texture) {
        texture = new_texture;
    }

    @Override
    public void dispose() {
        if (this.texture != null) {
            texture.getTexture().dispose();
        }
        for(Animator animator : animationManager.getAnimations()){
            if (animator.getCurrentTexture() != null) {
                animator.getCurrentTexture().getTexture().dispose();
            }
        }
    }

}
