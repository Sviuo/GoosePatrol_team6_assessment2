package io.github.goosegame.Util;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Circle;
import io.github.goosegame.Animation.AnimationManager;
import io.github.goosegame.Animation.Animator;

/**
 * Shared abstract  class for anything in the world with a position, circular hitbox, and optional animation.
 * Keeps hold of shared functionality to stop using 'instanceof'
 */
public abstract class Body {
    protected final AnimationManager mainAnimations = new AnimationManager();
    public final Circle hitbox;                               // body hitbox
    protected TextureRegion drawnTexture;                     // drawn texture of body
    protected float hitbox_radius;                            // scaled hitbox

    protected final float SCALE;                              // scale of body - scales texture and radius

    public Body(float startX, float startY, float radius, float scale) {
        this.SCALE = scale;
        this.hitbox_radius = radius * scale;
        this.hitbox = new Circle(startX, startY, hitbox_radius);
    }

    // --- Abstract methods --- //
    public abstract void update(float delta);

    /**
     * If texture present, it's drawn on screen centered over hitbox
     * @param batch current draw batch
     */
    public void draw(float delta, SpriteBatch batch) {
        if (drawnTexture != null) {
            batch.draw(drawnTexture, getX(), getY(), getWidth(), getHeight());
        }
    }

    /**
     * Draws hitbox circle - used for debugging
     * @param shapeRenderer needed to draw the circle hitbox
     */
    public void drawHitbox(ShapeRenderer shapeRenderer) {
        shapeRenderer.circle(hitbox.x, hitbox.y, hitbox_radius, 12);
    }

    /**
     * Checks for hitbox overlap with another 'Body'
     * @param other other Body
     * @return true if overlaps
     */
    public boolean overlaps(Body other) {
        if (other == null || other == this) {
            return false;
        }
        return this.hitbox.overlaps(other.hitbox);
    }

    /**
     * Updates the current animation and applies its frame if found
     * @param delta time since last render call
     * @param tag animation tag
     */
    protected void animate(float delta, String tag) {
        TextureRegion frame = mainAnimations.animate(delta, tag);
        if (frame != null) {
            setDrawnTexture(frame);
        }
    }

    // --- Getters and Setters --- //
    public float getCentreY() {
        return hitbox.y;
    }

    public float getCentreX() {
        return hitbox.x;
    }

    public float getX() {
        return getCentreX() - (getWidth() / 2f);
    }

    public float getY() {
        return getCentreY()- (getHeight() / 2f);
    }

    public float getHitbox_radius() {
        return hitbox_radius;
    }

    public void setCentreX(float n_x) {
        hitbox.x = n_x;
    }

    public void setCentreY(float n_y) {
        hitbox.y = n_y;
    }

    public void setDrawnTexture(TextureRegion new_texture) {
        drawnTexture = new_texture;
    }

    // Animator constructor already checks for validity of params
    public void addAnimationTexture(Texture spriteSheet, int rows, int cols, int fps, String tag) {
        mainAnimations.add(new Animator(spriteSheet, rows, cols, fps, tag));
    }

    // Getters that use textures may have to deal with a null texture
    public float getWidth() {
        if (drawnTexture != null) {
            return drawnTexture.getRegionWidth() * SCALE;
        }
        return hitbox_radius * 2f;
    }

    public float getHeight() {
        if (drawnTexture != null) {
            return drawnTexture.getRegionHeight() * SCALE;
        }
        return hitbox_radius * 2f;
    }
}

