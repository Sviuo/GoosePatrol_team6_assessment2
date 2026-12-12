package io.github.goosegame.Entities;

import com.badlogic.gdx.utils.Array;
import io.github.goosegame.WorldObjects.WorldObject;

/**
 * A class that just has a hitbox and no texture for easy collision with players and geese
 */
public class Collider extends Entity {

    public Collider(float startX, float startY, float radius, Player player, Array<Goose> geese, Array<WorldObject> worldObjects) {
        super(startX, startY, radius, 1f, player, geese, worldObjects);
    }

    @Override
    public void update(float delta) {

    }

    @Override
    public void dispose() {
        texture.getTexture().dispose();
    }
}
