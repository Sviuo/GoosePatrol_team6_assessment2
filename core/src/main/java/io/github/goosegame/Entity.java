package io.github.goosegame;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.*;

public abstract class Entity {

    public Vector2 velocity = new Vector2(0, 0);
    public Circle hitbox;
    protected float hitbox_radius;
    protected int speed = 120;
    protected Texture texture;
    protected float scale;

    public Entity(Texture texture, float startX, float startY, float radius, float scale) {
        this.texture = texture;
        this.scale = scale;
        hitbox_radius = radius * scale;
        hitbox = new Circle(startX, startY, hitbox_radius);
        this.hitbox.setPosition(startX, startY);
    }

    public Entity() {
    }

    public void draw(SpriteBatch batch) {
        batch.draw(texture, getX(), getY(), getWidth(), getHeight());
    }

    public void drawHitbox(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(1, 0, 0, 1);
        shapeRenderer.circle(hitbox.x, hitbox.y, hitbox_radius, 12);
    }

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

    public float getCentreY() {
        return hitbox.y;
    }
    public float getCentreX() {
        return hitbox.x;
    }
    public float getX() {
        return hitbox.x - (texture.getWidth()*scale)/2f;
    }
    public float getY() {
        return hitbox.y - (texture.getHeight()*scale)/2f;
    }
    public float getHitbox_radius() {
        return hitbox_radius;
    }
    public float getWidth(){
        return texture.getWidth()*scale;
    }
    public float getHeight() {
        return texture.getHeight()*scale;
    }
    public void setCentreX(float n_x) {hitbox.x = n_x;}
    public void setCentreY(float n_y) {hitbox.y = n_y;}
}
