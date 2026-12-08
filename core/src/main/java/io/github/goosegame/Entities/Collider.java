package io.github.goosegame.Entities;

import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entity;
import io.github.goosegame.Util.ObjectOperations;

/**
 * A class that just has a hitbox and no texture for easy collision with players and geese
 */
public class Collider extends Entity {

    private static final float RAD = 2.6f;

    public Collider(float startX, float startY) {
        super(null, startX, startY, RAD, 1f);
    }

    public void update(float delta, Array<Goose> geese, Player player) {

        for (int i = 0; i < geese.size; ++i) {
            if (this.overlaps(geese.get(i))) {
                ObjectOperations.separate(geese.get(i), this);
            }
        }

        if (this.overlaps(player)) ObjectOperations.separate(player, this);
    }
}
