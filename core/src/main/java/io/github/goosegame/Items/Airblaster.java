package io.github.goosegame.Items;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.goosegame.Entities.Player;

/**
 * Shoots an air projectile at geese to disperse them
 */
public class Airblaster extends Item{

    private final TextureRegion airblasterTexture;
    private final TextureRegion airProjectileTexture;

    private static final int MAX_AMOUNT = 5;               // Max amount the player can hold of this item
    private static final float COOLDOWN = 5f;              // time between uses
    private static final float PICKUP_RADIUS = 30f;        // range of pickup hitbox
    private static final float BASE_RADIUS = 200f;         // Base radius
    private static final float SCALE = 0.6f;               // Scale - scales radius and texture

    public Airblaster(String name, float n_x, float n_y, Player player, Inventory inventory, TextureRegion airblasterTexture, TextureRegion airProjectileTexture) {
        super(name, 1f, true, MAX_AMOUNT, n_x, n_y, PICKUP_RADIUS, COOLDOWN, SCALE, player, inventory);

        this.airblasterTexture = airblasterTexture;
        this.airProjectileTexture = airProjectileTexture;

        setTexture(airblasterTexture);
        setPlacedTexture(airProjectileTexture);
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
