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

    protected float hitboxOffsetX = 0;                        // offsets the hitbox if needed
    protected float hitboxOffsetY = 0;                        // offsets tbe hitbox if needed

    public Body(float startX, float startY, float radius, float scale) {
        this.SCALE = scale;
        this.hitbox_radius = radius * scale;
        this.hitbox = new Circle(startX, startY, hitbox_radius);
    }
    public Body(float startX, float startY, float radius, float scale, float hitboxOffsetX, float hitboxOffsetY) {
        this.SCALE = scale;
        this.hitbox_radius = radius * scale;
        this.hitboxOffsetY = hitboxOffsetY;
        this.hitboxOffsetX = hitboxOffsetX;
        this.hitbox = new Circle(startX + hitboxOffsetX, startY + hitboxOffsetY, hitbox_radius);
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

    /**
     * @return x pos center of hitbox
     */
    public float getHitboxCentreX() {return hitbox.x; }

    /**
     * @return y pos center of hitbox
     */
    public float getHitboxCentreY() {return hitbox.y; }

    /**
     * @return y pos center of body i.e. Hitbox.y adjusted by offset
     */
    public float getCentreY() {
        return hitbox.y - hitboxOffsetY;
    }

    /**
     * @return x pos center of body i.e. Hitbox.x adjusted by offset
     */
    public float getCentreX() {
        return hitbox.x - hitboxOffsetX;
    }

    /**
     * @return x pos of bottom left corner for drawing textures. This puts the center of the texture over 'Centrex'
     */
    public float getX() {
        return getCentreX() - (getWidth() / 2f);
    }

    /**
     * @return y pos of bottom left corner for drawing textures. This puts the center of the texture over 'CenterY'
     */
    public float getY() {
        return getCentreY() - (getHeight() / 2f);
    }

    /**
     * @return radius of hitbox
     */
    public float getHitbox_radius() {
        return hitbox_radius;
    }

    /**
     * @param n_x new center X of body - hitbox adjusted with offset
     */
    public void setCentreX(float n_x) {
        hitbox.x = n_x + hitboxOffsetX;
    }

    /**
     * @param n_y new center Y of body - hitbox adjusted with offset
     */
    public void setCentreY(float n_y) {
        hitbox.y = n_y + hitboxOffsetY;
    }

    /**
     * @param n_x new hitbox center X of body
     */
    public void setHitboxCentreX(float n_x) {hitbox.x = n_x; }

    /**
     * @param n_y new hitbox center Y of body
     */
    public void setHitboxCentreY(float n_y) {hitbox.y = n_y; }

    /**
     * @param new_texture becomes new drawn texture of body
     */
    public void setDrawnTexture(TextureRegion new_texture) {
        drawnTexture = new_texture;
    }

    /**
     * Adds a new spritesheet to body for animation.
     * @param spriteSheet the spritesheet to be added
     * @param rows how many rows the spritesheet has
     * @param cols how many columns the spritesheet has
     * @param fps how many fps the animation should play at
     * @param tag the string to reference the animation
     */
    public void addAnimationTexture(Texture spriteSheet, int rows, int cols, int fps, String tag) {
        mainAnimations.add(new Animator(spriteSheet, rows, cols, fps, tag));
    }

    /**
     * @return width of the scaled texture representing the body
     */
    public float getWidth() {
        if (drawnTexture != null) {
            return drawnTexture.getRegionWidth() * SCALE;
        }
        return hitbox_radius * 2f;
    }

    /**
     * @return height of the scaled texture representing the body
     */
    public float getHeight() {
        if (drawnTexture != null) {
            return drawnTexture.getRegionHeight() * SCALE;
        }
        return hitbox_radius * 2f;
    }
}

