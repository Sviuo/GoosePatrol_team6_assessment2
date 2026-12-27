package io.github.goosegame.Entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.utils.Null;
import io.github.goosegame.Items.Item;
import io.github.goosegame.Util.Body;
import io.github.goosegame.Util.ObjectOperations;

public class Goose extends Entity {
    // Goose pathfinding
    private final Body target;                   // default target
    public Item targetedItem;
    float targetX;
    float targetY;

    // World Bounds
    private final float worldWidth;
    private final float worldHeight;

    // used for checking if geese stuck
    // when 'potentially stuck' for STUCK_TIME - a goose is deemed stuck
    private final float STUCK_TIME = 3f;         // threshold before deemed stuck
    private float stuckTimer;                    // current time been potentially stuck
    private float last_x = -100f;                // last x position used for finding out if goose is stuck - initialized to -100 so won't trigger stuck
    private float last_y = -100f;                // last y position used for finding out if goose is stuck - initialized to -100 so won't trigger stuck


    // Goose constants
    protected final static float SPEED = 60f;                        // base speed of goose
    protected final static float SCARED_SPEED_MULTI = 1.9f;          // multiplier when running away - for example running away from megaphone
    protected final static float BASE_RADIUS = 10f;                  // base radius - is scaled by the constructor

    // Goose values
    private float maxScareDuration;                  // total time scared for
    private float scareDuration;                     // time left on scareStatus
    private float speed;                             // current speed of goose

    // --- Constructors --- //
    /**
     * Default start pos is center of the gameworld
     * @param scale   scale of goose - scales hitbox too
     */
    public Goose(float startX, float startY, float scale, float worldWidth, float worldHeight, Body target, Texture toward_sheet, Texture away_sheet, Texture left_sheet, Texture right_sheet) {
        super(startX, startY, BASE_RADIUS, scale);
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        this.target = target;
        this.speed = SPEED;

        addAnimationTexture(toward_sheet, 1, 4, 6 , "forward");
        addAnimationTexture(away_sheet, 1, 4, 6, "away");
        addAnimationTexture(left_sheet, 1, 4, 6, "left");
        addAnimationTexture(right_sheet, 1, 4, 6, "right");
    }

    // --- methods --- //
    @Override
    public void update(float delta) {
        // Checks if goose has moved enough - if not increments stuck timer
        // Moves goose once stuckTimer reaches the max. Clears timer when goose moves enough
        float dx = getCentreX() - last_x;
        float dy = getCentreY() - last_y;
        float minMove = SPEED * delta * 0.5f;
        if (dx * dx + dy * dy < minMove * minMove) {
            stuckTimer += delta;
        } else {
            stuckTimer = 0f;
        }

        // Updates last co-ordinate
        last_x = getCentreX();
        last_y = getCentreY();

        // Resets speed
        speed = SPEED;

        // If goose is scared reduces scared timer and sets target
        if (scareDuration > 0f) {
            scareDuration -= delta;
        }

        // Sets target to targeted item or to default - usually player
        if (targetedItem != null) {
            targetX = targetedItem.getPlacedX();
            targetY = targetedItem.getPlacedY();
        }
        else {
            targetX = target.getCentreX();
            targetY = target.getCentreY();
        }

        // Gets velocity to get to target and normalizes it
        velocity.x = targetX - hitbox.x;
        velocity.y = targetY - hitbox.y;
        velocity.nor();

        // If scared inverts velocity so goose runs away from target
        if (scareDuration > 0f && maxScareDuration > 0f) {
            velocity.scl(-1f);
            speed *= SCARED_SPEED_MULTI * (scareDuration / maxScareDuration);
        }

        // Moves goose, if goose over targeted item doesn't move with extended radius
        if (!(targetedItem != null && ObjectOperations.contains(new Circle(getCentreX(), getCentreY(), getHitbox_radius()*2), targetedItem.getPlacedX(), targetedItem.getPlacedY()))) {
            hitbox.x += velocity.x * speed * delta;
            hitbox.y += velocity.y * speed * delta;
        }


        // Sets the animation for the goose
        if (velocity.x > 0 && Math.abs(velocity.x) >= Math.abs(velocity.y)) {
            animate(delta, "right");
        } else if (velocity.x < 0 && Math.abs(velocity.x) >= Math.abs(velocity.y)) {
            animate(delta, "left");
        } else if (velocity.y > 0 && Math.abs(velocity.y) > Math.abs(velocity.x)) {
            animate(delta, "away");
        } else if (velocity.y < 0 && Math.abs(velocity.y) > Math.abs(velocity.x)) {
            animate(delta, "forward");
        }

        // Clamps to world bounds and clears targeting - targeting is SET elsewhere
        clampToWorld(worldWidth, worldHeight);
        targetedItem = null;
    }


    /**
     * @param other Body to compare
     * @return distance from goose relative to the game world
     */
    public double distanceFrom(Body other) {
        float dist_x = other.getCentreX() - getCentreX();
        float dist_y = other.getCentreY() - getCentreY();
        return Math.sqrt((dist_x * dist_x) + (dist_y * dist_y));
    }

    /**
     * Triggered by item that causes the goose tp be scared
     * @param duration the amount of time the goose will be scared for
     */
    public void scare(float duration) {
        if (duration <= 0f) {
            return;
        }
        maxScareDuration = duration;
        scareDuration = duration;
    }

    /**
     * @return true when scareDuration is greater than 0
     */
    public boolean isScared() {
        return scareDuration > 0f;
    }

    /**
     * @return true when goose is stuck i.e stuckTimer surpasses STUCK_TIME
     */
    public boolean isStuck() {
        return stuckTimer > STUCK_TIME;
    }

    /**
     * Unsticks the goose - setting its timer to 0
     */
    public void unstuck() {
        stuckTimer = 0f;
    }

    /**
     * Sets new target item for goose.
     * Returns old target item.
     * @param newTarget new target item
     * @return old target item - may return Null
     */
    @Null
    public Item setTargetedItem(Item newTarget) {
        Item oldItem = targetedItem;
        targetedItem = newTarget;
        return oldItem;
    }
}



