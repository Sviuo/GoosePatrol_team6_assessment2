package io.github.goosegame.WorldObjects;

import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.Entity;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Items.Inventory;
import io.github.goosegame.Screens.Screen;

/**
 * A class that just has a hitbox and no texture for easy collision with players and geese
 */
public class Collider extends WorldObject {

    public Collider(float startX, float startY, float radius) {
        super(startX, startY, radius, 1f, true);
    }

    @Override
    public void update(float delta) {

    }

}
