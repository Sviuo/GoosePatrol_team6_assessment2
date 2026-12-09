package io.github.goosegame;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.*;

public abstract class Entity {

    public Vector2 velocity = new Vector2(0, 0);
    public Circle hitbox;
    protected float hitbox_radius;
    protected int speed;
    protected Texture texture;
    protected float scale;

    public Entity(Texture texture, float startX, float startY, float radius, float scale) {
        this.texture = texture;
        this.scale = scale;
        hitbox_radius = radius * scale;
        hitbox = new Circle(startX, startY, hitbox_radius);
        this.hitbox.setPosition(startX, startY);
    }

    /**
     * If texture present, it's drawn on screen over hitbox
     * @param batch needed to draw texture
     */
    public void draw(SpriteBatch batch) {
        if (texture != null) batch.draw(texture, getX(), getY(), getWidth(), getHeight());
    }

    /**
     * Draws hitbox
     * @param shapeRenderer needed to draw the circle hitbox of entity
     */
    public void drawHitbox(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(1, 0, 0, 1);
        shapeRenderer.circle(hitbox.x, hitbox.y, hitbox_radius, 12);
    }

    /**
     * Checks for hitbox overlap
     * @param other other object
     * @return true if overlaps
     */
    public boolean overlaps(Object other) {
        if (other instanceof Entity && other != this) {
            return ((Entity) other).hitbox.overlaps(this.hitbox);
        }
        if (other instanceof WorldObject){
            return ((WorldObject) other).hitbox.overlaps(this.hitbox);
        }
        else {
            return false;
        }
    }

    /**
     * Clamps entity x and y
     */
    public void clampToWorld() {
        hitbox.x = MathUtils.clamp(hitbox.x, getWidth() / 2f, GameScreen.WORLD_WIDTH - getWidth() / 2f);
        hitbox.y = MathUtils.clamp(hitbox.y, getHeight() / 2f, GameScreen.WORLD_HEIGHT - getHeight() / 2f);
    }

    // --- Getters and Setters --- //
    public float getCentreY() {
        return hitbox.y;
    }
    public float getCentreX() {
        return hitbox.x;
    }
    public float getHitbox_radius() {return hitbox_radius;}
    public float getSpeed() {return speed;}
    public void setCentreX(float n_x) {hitbox.x = n_x;}
    public void setCentreY(float n_y) {hitbox.y = n_y;}


    // getters that use textures MAY have to deal with a null texture -
    // 2nd return statement just precaution as they should be almost equivalent
    public float getWidth(){
        if (texture != null)
            return texture.getWidth()*scale;
        return hitbox_radius*2;}
    public float getHeight() {
        if (texture != null)
            return texture.getHeight()*scale;
        return hitbox_radius*2;}
    public float getX() {
        if (texture != null)
            return hitbox.x - (texture.getWidth()*scale)/2f;
        return hitbox.x - hitbox_radius;
    }
    public float getY() {
        if (texture != null)
            return hitbox.y - (texture.getHeight()*scale)/2f;
        return hitbox.y - hitbox_radius;
    }
}
