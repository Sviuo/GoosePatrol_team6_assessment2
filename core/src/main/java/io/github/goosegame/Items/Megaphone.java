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


public class Megaphone extends Item {

    // Constants
    private final float MULTI = 0.1f;                    // multiplier added for each goose. Makes getting more geese in 1 go beneficial to score.
    private final int SCORE_PER_GOOSE = 10;               // score rewarded for each scared goose
    private static final int MAX_AMOUNT = 10;
    private static final float SCALE = 0.6f;              // scale - scales radius and texture
    private static final float DURATION = 2.5f;             // duration of placed megaphone
    private static final float COOLDOWN = 4f;             // cooldown in seconds
    private final static float PICKUP_RADIUS = 30f;       // range of pickup hitbox
    private static final float BASE_RADIUS = 220f;        // Base Area of effect radius - gets scaled
    private static final float SCARE_TIME = 4.5f;         // time goose is scared for - geese closer to edge of radius scared for less time proportionally

    // Objects and global variables
    private final float radius = BASE_RADIUS * SCALE;     // scaled radius
    private final ObjectTable objectTable;                // local objectTable reference
    private final Array<Entity> near = new Array<>();     // all entities in a given radius (movingRadius)
    private final Array<Entity> scared = new Array<>();   // contains all geese caught by the megaphone
    float movingRadius = 0f;                              // moving radius front of megaphone


    public Megaphone(float n_x, float n_y, Player player, Inventory inventory, ObjectTable objectTable, TextureRegion megaphoneTexture) {
        super("Megaphone", DURATION, true, MAX_AMOUNT, n_x, n_y, PICKUP_RADIUS, COOLDOWN, SCALE, player, inventory);
        this.objectTable = objectTable;
        setTexture(megaphoneTexture);
        inInventory = true;
    }


    /**
     * Checks if item has finished being used. Checks for geese in radius and stuns them
     * @param delta time since last render call
     */
    @Override
    public void update(float delta) {
        super.update(delta);

        // reset values and add score when just finished
        if (justFinished) {
            player.addItemScore(getScore());
            movingRadius = 0f;
            scared.clear();
        }

        //
        if (onFloor && objectTable != null) {
            movingRadius = radius * (DURATION - timeLeft) / DURATION;
            objectTable.getNearbyEntities(placedX, placedY, movingRadius, near);

            // use dst2 as it's faster + more accurate than dst from libGDX library - doesn't sqrt
            float radiusSq = movingRadius * movingRadius;
            for (int i = 0; i < near.size; ++i) {
                if (near.get(i) instanceof Goose goose) {
                    if (Vector2.dst2(getPlacedX(), getPlacedY(), goose.getCentreX(), goose.getCentreY()) <= radiusSq) {
                        if (!goose.isScared()) {
                            // Only Scares a goose once - goose not scared whilst already scared
                            goose.scare(SCARE_TIME * (1 - (movingRadius/radius)));
                            if (!scared.contains(goose, true))
                                scared.add(goose);
                        }
                    }
                    // Continually sets scared goose target
                    if (goose.isScared()) goose.setTargetedItem(this);
                }
            }
        }
    }

    /**
     * @return score based on number of geese scared
     */
    @Override
    public int getScore() {
        int score = 0;
        float currentMultiplier = 1;
        for (int i = 0; i < scared.size; ++i) {
            score += (int)(SCORE_PER_GOOSE * currentMultiplier);
            currentMultiplier += MULTI;
        }
        Gdx.app.log("Score", score + " points");
        Gdx.app.log("Got with megaphone" , scared.size + " geese");
        Gdx.app.log("Multiplier reached", "x" + currentMultiplier + "\n\n");
        return score;
    }

    @Override
    public Item copy() {
        return new Megaphone(x, y, player, inventory, objectTable, texture);
    }

    /**
     * Drawn when being placed on the ground needs a special draw effect of some kind
     * @param shapeRenderer shape renderer batch
     * @param delta time since last render call
     */
    public void drawPlacedEffect(ShapeRenderer shapeRenderer, float delta) {
        if (onFloor) {
            shapeRenderer.setColor(1, 1, 1, 1);
            shapeRenderer.circle(placedX, placedY, movingRadius, 30);

            if (Main.DEBUG) {
                shapeRenderer.setColor(1, 0, 0, 1);
                shapeRenderer.circle(placedX, placedY, radius, 30);
            }
        }
    }

}
