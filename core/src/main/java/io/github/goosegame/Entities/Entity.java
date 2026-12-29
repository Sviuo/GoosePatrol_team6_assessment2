package io.github.goosegame.Entities;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.*;
import io.github.goosegame.Util.Body;

public abstract class Entity extends Body {
    protected final Vector2 velocity = new Vector2(0, 0);          // velocity of entity
    protected final float BASE_RADIUS;                             // base radius - is scaled by the constructor

    public Entity(float startX, float startY, float radius, float scale) {
        super(startX, startY, radius, scale);
        BASE_RADIUS = radius;
    }
    public Entity(float startX, float startY, float radius, float scale, float hitboxOffsetX, float hitboxOffsetY) {
        super(startX, startY, radius, scale, hitboxOffsetX, hitboxOffsetY);
        BASE_RADIUS = radius;
    }


    /**
     * Draws hitbox in red
     * @param shapeRenderer needed to draw the circle hitbox of entity
     */
    public void drawHitbox(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(1, 0, 0, 1);
        shapeRenderer.circle(hitbox.x, hitbox.y, hitbox_radius, 12);
    }

    /**
     * Clamps entity x and y to passed values
     */
    public void clampToWorld(float worldWidth, float worldHeight) {
        float n_x = MathUtils.clamp(getCentreX(), getWidth() / 2f, worldWidth - getWidth() / 2f);
        float n_y = MathUtils.clamp(getCentreY(), getHeight() / 2f, worldHeight - getHeight() / 2f);
        setCentreX(n_x);
        setCentreY(n_y);
    }
}
