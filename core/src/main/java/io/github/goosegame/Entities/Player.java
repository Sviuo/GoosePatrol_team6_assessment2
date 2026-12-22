package io.github.goosegame.Entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import io.github.goosegame.Items.Inventory;
import io.github.goosegame.Items.Item;

public class Player extends Entity {

    private int eventScore;
    private int itemScore;
    private boolean slowed;

    private final float worldWidth;
    private final float worldHeight;
    private final Inventory inventory;                   // players inventory

    // Player Constants
    private static final float BASE_RADIUS = 7f;         // base radius - is scaled by constructor
    private static final float SLOWED_MULTI = 0.7f;      // slowness multiplier
    private static final float SPEED = 100f;             // base speed



    /**
     * Default start pos is (0,0)
     * @param scale scale of player - scales hitbox too
     */
    public Player(float startX, float startY, float scale, float worldWidth, float worldHeight, Inventory inventory, Texture idle_sheet, Texture toward_sheet, Texture away_sheet, Texture left_sheet, Texture right_sheet) {
        super(startX, startY, BASE_RADIUS, scale);
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        this.inventory = inventory;

        addAnimationTexture(toward_sheet, 1, 4, 6 , "forward");
        addAnimationTexture(idle_sheet, 1, 2, 2, "idle");
        addAnimationTexture(away_sheet, 1, 4, 6, "away");
        addAnimationTexture(left_sheet, 1, 4, 6, "left");
        addAnimationTexture(right_sheet, 1, 4, 6, "right");
    }

    // --- Methods --- //
    @Override
    public void update(float delta) {

        // Gets current speed
        float speed = slowed ? SPEED * SLOWED_MULTI : SPEED;

        // Checks each item to see if it needs to be used based on inputs
        if (inventory != null) {
            int maxKeySlots = Math.min(inventory.getSlotCount(), 9);
            for (int i = 0; i < maxKeySlots; ++i) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + i)) {
                    Item item = inventory.getItemAt(i);
                    if (item != null && item.getAmount() > 0) {
                        item.useItem();
                    }
                }
            }
        }

        // Sets velocity based on input
        velocity.set(0, 0);
        if (Gdx.input.isKeyPressed(Input.Keys.UP) && getCentreY() + (getHeight() / 2f) < worldHeight) {
            velocity.y += 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) && getCentreY() - (getHeight() / 2f) > 0) {
            velocity.y -= 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) && getCentreX() - (getWidth() / 2f) > 0) {
            velocity.x -= 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) && getCentreX() + (getWidth() / 2f) < worldWidth) {
            velocity.x += 1;
        }

        // Animates player based one velocity
        if (velocity.x > 0) {
            animate(delta, "right");
        } else if (velocity.x < 0) {
            animate(delta, "left");
        } else if (velocity.y > 0) {
            animate(delta, "away");
        } else if (velocity.y < 0) {
            animate(delta, "forward");
        } else {
            animate(delta, "idle");
        }

        // Move player
        velocity.nor();
        hitbox.x += velocity.x * speed * delta;
        hitbox.y += velocity.y * speed * delta;

        // Clamp to world boundary
        clampToWorld(worldWidth, worldHeight);
    }



    public void setSlowed(boolean slowed) {
        this.slowed = slowed;
    }

    public boolean isSlowed() {return slowed;}

    /**
     * Adds amount to eventScore
     * @param amount score value of triggered event - can be negative
     */
    public void addEventScore(int amount) { eventScore += amount; }

    /**
     * Adds amount to itemScore
     * @param amount score for item usage - can be negative
     */
    public void addItemScore(int amount) {itemScore += amount;}

    public int getScore() {
        return itemScore + eventScore;
    }
}
