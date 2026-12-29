package io.github.goosegame.WorldObjects;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.goosegame.Util.Body;

/**
 * Class to express bodies that may or may not collide and are static
 */
public abstract class WorldObject extends Body {

    private final boolean isCollidable;          // decides whether a world object has collision or not

    public WorldObject(float n_x, float n_y, float radius, float scale, boolean n_isCollidable) {
        super(n_x, n_y, radius, scale);
        isCollidable = n_isCollidable;
    }

    /**
     * Draws hitbox circle - used for debugging
     * @param shapeRenderer needed to draw the circle hitbox
     */
    @Override
    public void drawHitbox(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(0, 0, 0, 1); // black hotbox for worldObjects
        shapeRenderer.circle(hitbox.x, hitbox.y, hitbox_radius, 12);
    }

    /**
     * Changes the position of worldObject's hitbox - this is attached to their textureRegion + offset if there is one
     * @param n_x new x pos
     * @param n_y new y pos
     */
    public void changePos(float n_x, float n_y) {
        setCentreX(n_x);
        setCentreY(n_y);
    }


    /**
     * Changes the radius of the worldObjects hitbox
     * @param rad new radius
     */
    public void changeRadius(int rad) {
        hitbox_radius = rad;
        hitbox.setRadius(rad);
    }

    /**
     * @return true if worldObject has collision
     */
    public boolean isCollidable() {
        return isCollidable;
    }
}
