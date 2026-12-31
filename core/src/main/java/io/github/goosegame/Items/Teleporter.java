package io.github.goosegame.Items;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.goosegame.Entities.Player;

/**
 * Teleports the player to where the current position of the users mouse is on screen.
 */
public class Teleporter extends Item{
    public Teleporter(String name, float DURATION, boolean stackingAllowed, int MAX_AMOUNT, float n_x, float n_y, float PICKUP_RADIUS, float COOLDOWN, float PLACED_SCALE, Player player, Inventory inventory) {
        super(name, DURATION, stackingAllowed, MAX_AMOUNT, n_x, n_y, PICKUP_RADIUS, COOLDOWN, PLACED_SCALE, player, inventory);
    }
    @Override
    public void update(float delta) {
        super.update(delta);
    }

    @Override
    public void useItem() {
        super.useItem();
    }

    @Override
    public void drawItem(SpriteBatch spriteBatch) {
        super.drawItem(spriteBatch);
    }

    @Override
    public int getScore() {
        return 0;
    }

    @Override
    public void drawPlacedEffect(ShapeRenderer shapeRenderer, float delta) {

    }

    @Override
    public Item copy() {
        return null;
    }
}
