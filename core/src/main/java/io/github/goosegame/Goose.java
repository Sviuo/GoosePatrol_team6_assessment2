package io.github.goosegame;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.graphics.Texture;
import io.github.goosegame.Items.Megaphone;
import io.github.goosegame.Util.ObjectOperations;

public class Goose extends Entity {
    float GOOSE_DETECTION_RANGE = 100000f;

    public Item targetedItem;
    float targetX;
    float targetY;

    private float scareDuration = 0f;
    private static float hitbox_radius = 10f;

    // --- Constructors --- //

    /**
     * Goose object
     *
     * @param texture texture of goose object
     * @param startX  x pos
     * @param startY  y pos
     * @param scale   scale of goose - scales hitbox too
     */
    public Goose(Texture texture, float startX, float startY, float scale) {
        super(texture, startX, startY, hitbox_radius, scale);
        this.speed = 70;
    }

    /**
     * Default start pos is (0,0)
     *
     * @param texture texture of goose object
     * @param scale   scale of goose - scales hitbox too
     */
    public Goose(Texture texture, float scale) {
        super(texture, GameScreen.WORLD_CENTRE_X, GameScreen.WORLD_CENTRE_Y, hitbox_radius, scale);
        this.speed = 70;
    }

    // --- methods --- //
    public double distanceFromPlayer(Player player) {
        float dist_x = player.getCentreX() - getCentreX();
        float dist_y = player.getCentreY() - getCentreY();

        return Math.sqrt((dist_x * dist_x) + (dist_y * dist_y));

    }

    public void scare(float duration) {
        scareDuration = duration;
    }

    public void update(float delta, Array<WorldObject> worldObjects, Array<Goose> geese, Player player) {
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
        // NOT A BUG - if goose scared and in range it triggers both of these statements.
        //      - this gives geese double speed (they are supposed to be scared after all)
        if (scareDuration > 0) {
            velocity.scl(-1);
            hitbox.x += velocity.x * speed * delta;
            hitbox.y += velocity.y * speed * delta;
        }
        if ((distance > 0 && distance < GOOSE_DETECTION_RANGE)) {
            // moves goose hitbox based on velocity
            hitbox.x += velocity.x * speed * delta;
            hitbox.y += velocity.y * speed * delta;
        }


        for (int i = 0; i < geese.size; ++i) {
            if (geese.get(i).hitbox.overlaps(this.hitbox) && this != geese.get(i)) {
                ObjectOperations.separate(geese.get(i), this);
            }
        }

        for (int i = 0; i < worldObjects.size; ++i) {
            if (this.overlaps(worldObjects.get(i)) && worldObjects.get(i).isCollidable())
                ObjectOperations.separate(this, worldObjects.get(i));
        }

        targetedItem = null;
    }

    public boolean isScared() {
        return scareDuration > 0;
    }
}


