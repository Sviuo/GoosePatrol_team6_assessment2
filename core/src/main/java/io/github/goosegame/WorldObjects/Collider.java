package io.github.goosegame.WorldObjects;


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
