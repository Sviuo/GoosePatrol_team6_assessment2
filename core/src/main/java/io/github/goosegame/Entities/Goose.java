package io.github.goosegame.Entities;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.graphics.Texture;
import io.github.goosegame.Entity;
import io.github.goosegame.GameScreen;
import io.github.goosegame.Item;
import io.github.goosegame.Util.ObjectOperations;
import io.github.goosegame.WorldObject;

public class Goose extends Entity {
    public Item targetedItem;
    float targetX;
    float targetY;

    private final float SPEED = 70;
    private final float SCARED_SPEED_MULT = 1.25f;
    private float scareDuration = 0f;
    private static float hitbox_radius = 10f;

    private float speed = 0;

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
    }

    /**
     * Default start pos is (0,0)
     *
     * @param texture texture of goose object
     * @param scale   scale of goose - scales hitbox too
     */
    public Goose(Texture texture, float scale) {
        super(texture, GameScreen.WORLD_CENTRE_X, GameScreen.WORLD_CENTRE_Y, hitbox_radius, scale);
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
        speed = SPEED;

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
            speed *= SCARED_SPEED_MULT;
        }

        hitbox.x += velocity.x * speed * delta;
        hitbox.y += velocity.y * speed * delta;



        for (int i = 0; i < geese.size; ++i) {
            if (geese.get(i).hitbox.overlaps(this.hitbox) && this != geese.get(i)) {
                ObjectOperations.separate(geese.get(i), this, 1f);
            }
        }

        if (this.overlaps(player)) ObjectOperations.separate(this, player, 0.5f);

        for (int i = 0; i < worldObjects.size; ++i) {
            if (this.overlaps(worldObjects.get(i)) && worldObjects.get(i).isCollidable())
                ObjectOperations.separate(this, worldObjects.get(i), 1f);
        }



        targetedItem = null;
    }

    public boolean isScared() {
        return scareDuration > 0;
    }
}


