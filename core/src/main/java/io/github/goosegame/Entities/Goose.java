package io.github.goosegame.Entities;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.graphics.Texture;
import io.github.goosegame.Entity;
import io.github.goosegame.GameScreen;
import io.github.goosegame.Item;
import io.github.goosegame.Util.ObjectOperations;
import io.github.goosegame.WorldObject;

public class Goose extends Entity {
    // goose pathfinding
    public Item targetedItem;
    float targetX;
    float targetY;

    // used for checking if geese stuck
    // when 'potentially stuck' for STUCK_TIME - a goose is deemed stuck
    private final float STUCK_TIME = 3f;         // threshold before deemed stuck
    private float stuckTimer;                    // current time been potentially stuck
    private float last_x = -100f;                // last x position used for finding out if goose is stuck - initialized to -100 so won't trigger stuck
    private float last_y = -100f;                // last y position used for finding out if goose is stuck - initialized to -100 so won't trigger stuck
    private float stuckMovement;                 // threshold amount of movement needed to be potentially

    // goose constants
    protected final static float SPEED = 70f;                       // base speed of goose
    protected final static float SCARED_SPEED_MULTI = 2f;           // multiplier when running away - for example running away from megaphone
    protected final static float BASE_RADIUS = 10f;                 // base radius - is scaled by the constructor

    // goose values
    private float maxScareDuration;                  // total time scared for
    private float scareDuration;                     // time left on scareStatus
    private float speed;                             // current speed of goose

    // --- Constructors --- //
    /**
     * Goose object
     *
     * @param texture texture of goose object
     * @param startX  x pos
     * @param startY  y pos
     * @param scale   scale of goose - scales hitbox too
     */
    public Goose(Texture texture, float startX, float startY, float scale,Player player, Array<Goose> geese, Array<WorldObject> worldObjects) {
        super(texture, startX, startY, BASE_RADIUS, scale, player, geese, worldObjects);
    }

    /**
     * Default start pos is center of the gameworld
     *
     * @param texture texture of goose object
     * @param scale   scale of goose - scales hitbox too
     */
    public Goose(Texture texture, float scale,Player player, Array<Goose> geese, Array<WorldObject> worldObjects) {
        super(texture, GameScreen.WORLD_CENTRE_X, GameScreen.WORLD_CENTRE_Y, BASE_RADIUS, scale, player, geese, worldObjects);
    }

    // --- methods --- //
    public void update(float delta) {
        // use delta so frame time drops/spikes don't trigger it
        stuckMovement = (speed * delta);

        // if movements since last update < stuckMovement increment stuckTimer - else clear timer
        if (Math.abs(getCentreX() - last_x) < stuckMovement && Math.abs(getCentreY() - last_y) < stuckMovement) stuckTimer += delta;
        else {
            stuckTimer = 0;
        }

        if (isStuck()) ObjectOperations.unstickGoose(this);

        last_x = getCentreX();
        last_y = getCentreY();

        speed = SPEED; //reset after checks as the checks are for the previous frame

        // Decrement scare timer
        if (scareDuration > 0) {
            scareDuration -= delta;
            if (targetedItem != null) {
                targetX = targetedItem.getPlacedX();
                targetY = targetedItem.getPlacedY();
            }
        } else {
            // sets goose target to be either placed item or player.
            if (targetedItem != null) {
                targetX = targetedItem.getPlacedX();
                targetY = targetedItem.getPlacedY();
            } else {
                targetX = player.getCentreX();
                targetY = player.getCentreY();
            }
        }

        // gets SLD from goose to target
        float dx = targetX - hitbox.x;
        float dy = targetY - hitbox.y;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        velocity.x = dx;
        velocity.y = dy;
        velocity.nor();

        // checks goose is scared and has a targeted item
        if (scareDuration > 0) {
            velocity.scl(-1);
            speed *= SCARED_SPEED_MULTI * (scareDuration/maxScareDuration); // slowly goes down as scar duration goes on
        }

        hitbox.x += velocity.x * speed * delta;
        hitbox.y += velocity.y * speed * delta;

        // not many world objects so we just check all of them
        for (int i = 0; i < worldObjects.size; ++i) {
            if (this.overlaps(worldObjects.get(i)) && worldObjects.get(i).isCollidable())
                ObjectOperations.separate(this, worldObjects.get(i), 1f);
        }

        clampToWorld();
        targetedItem = null;
    }

    public double distanceFromPlayer(Player player) {
        float dist_x = player.getCentreX() - getCentreX();
        float dist_y = player.getCentreY() - getCentreY();

        return Math.sqrt((dist_x * dist_x) + (dist_y * dist_y));

    }

    public void scare(float duration) {
        maxScareDuration = duration;
        scareDuration = duration;
    }

    public boolean isScared() {
        return scareDuration > 0;
    }

    public boolean isStuck() {
        return stuckTimer > STUCK_TIME && ObjectOperations.isOffScreen(this);
    }

    public void unstuck() {
        stuckTimer = 0;
    }
}


