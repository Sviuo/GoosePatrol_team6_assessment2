package io.github.goosegame.Items;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import io.github.goosegame.Util.ObjectTable;
import io.github.goosegame.Main;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Entities.Goose;
import com.badlogic.gdx.utils.Array;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import io.github.goosegame.Entities.Entity;


public class Seeds extends Item {

    // Constants
    private final float MULTI = 0.1f;                     // multiplier for each goose. Makes getting more geese in 1 go beneficial to score.
    private final int SCORE_PER_GOOSE = 10;                // score rewarded for each goose fed
    private static final int MAX_AMOUNT = 5;               // Max amount the player can hold of this item
    private static final float COOLDOWN = 5f;              // time between uses
    private static final float PICKUP_RADIUS = 30f;        // range of pickup hitbox
    private static final float DURATION = 5f;              // item usage duration in seconds
    private static final float BASE_RADIUS = 200f;         // Base radius
    private static final float SCALE = 0.6f;               // Scale - scales radius and texture

    // Objects and global variables
    private final float radius = BASE_RADIUS * SCALE;      // scaled radius
    private final ObjectTable objectTable;                 // objectTable for easy lookup
    private final TextureRegion openSeeds;                 // alternate texture
    private final Array<Entity> near = new Array<>();      // array containing all entities in range of seeds
    private final Array<Entity> fed = new Array<>();       // contains all entities fed by this object

    public Seeds(float n_x, float n_y, Player player, Inventory inventory, ObjectTable objectTable, TextureRegion seedsTexture, TextureRegion openSeedsTexture) {
        super("Seed",DURATION, true, MAX_AMOUNT, n_x, n_y, PICKUP_RADIUS, COOLDOWN, SCALE, player, inventory);
        this.objectTable = objectTable;
        this.openSeeds = openSeedsTexture;
        setTexture(seedsTexture);
    }

    /**
     * Uses item. Sets position to the players position, changes texture, 'clears' item and changes state to 'placed'.
     */
    @Override
    public void useItem() {
        if (cooldown > 0f || amount <= 0) return;
        super.useItem();
        placedTexture = openSeeds;
    }

    @Override
    public Item copy() {
        return new Seeds(x, y, player, inventory, objectTable, texture, openSeeds);
    }

    @Override
    public int getScore() {
        int score = 0;
        float currentMultiplier = 1.0f;
        for (int i = 0; i < fed.size; ++i) {
            score += (int)(SCORE_PER_GOOSE * currentMultiplier);
            currentMultiplier += MULTI;
        }
        Gdx.app.log("Score", score + " points");
        Gdx.app.log("Got with seeds" , fed.size + " geese");
        Gdx.app.log("Multiplier reached", "x" + currentMultiplier + "\n\n");
        return score;
    }

    /**
     * Updates itemDuration every render call and checks if the state needs changing
     * @param delta time since last render call
     */
    @Override
    public void update(float delta) {
        super.update(delta);

        // when item just finished adds the score accumulated during usage
        if (justFinished) {
            player.addItemScore(getScore());
            fed.clear();
        }

        if (onFloor && objectTable != null) {
            objectTable.getNearbyEntities(getPlacedX(), getPlacedY(), radius, near);

            float radiusSq = radius * radius;
            for (int i = 0; i < near.size; ++i) {
                if (near.get(i) instanceof Goose goose && !goose.isScared()) {
                    if (Vector2.dst2(getPlacedX(), getPlacedY(), goose.getCentreX(), goose.getCentreY()) <= radiusSq) {
                        goose.setTargetedItem(this);
                        if (!fed.contains(goose, true))
                            fed.add(goose);
                    }
                }
            }
        }
    }

    /**
     * draws a special effect for when placed - Draws circle to show effect radius
     * @param delta         time since last render call
     * @param shapeRenderer shape renderer batch
     */
    public void drawPlacedEffect(ShapeRenderer shapeRenderer, float delta) {
        if (Main.DEBUG && onFloor) {
            shapeRenderer.setColor(1, 0, 0, 1);
            shapeRenderer.circle(placedX, placedY, radius, 32);
        }
    }
}


