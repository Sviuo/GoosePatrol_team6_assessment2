package io.github.goosegame.Entities;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import io.github.goosegame.Animation.AnimationManager;
import io.github.goosegame.Animation.Animator;
import io.github.goosegame.Items.Inventory;
import io.github.goosegame.Screens.GameScreen;
import io.github.goosegame.Screens.Screen;
import io.github.goosegame.Util.Body;
import io.github.goosegame.WorldObjects.WorldObject;

public abstract class Entity extends Body {
    protected final Vector2 velocity = new Vector2(0, 0);    // velocity of entity
    protected final float BASE_RADIUS;                             // base radius - is scaled by the constructor

    public Entity(float startX, float startY, float radius, float scale) {
        super(startX, startY, radius, scale);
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
     * Clamps entity x and y
     */
    public void clampToWorld(float worldWidth, float worldHeight) {
        hitbox.x = MathUtils.clamp(hitbox.x, getWidth() / 2f, worldWidth - getWidth() / 2f);
        hitbox.y = MathUtils.clamp(hitbox.y, getHeight() / 2f, worldHeight - getHeight() / 2f);
    }
}
