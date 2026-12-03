package io.github.goosegame;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public abstract class WorldObject {

    private float x;
    private float y;
    private float hitbox_rad;
    private boolean isCollidable;

    private Texture texture;
    protected Circle hitbox;


    public WorldObject(Texture texture, float n_x, float n_y, float hitbox_rad, boolean n_isCollidable) {
        x = n_x;
        y = n_y;
        hitbox = new Circle(x + hitbox_rad, y + hitbox_rad, hitbox_rad);
        this.hitbox_rad = hitbox_rad;
        this.texture = texture;

        isCollidable = n_isCollidable;
    }


    public boolean isCollidable() {
        return isCollidable;
    }


    public void changePos(float n_x, float n_y) {
        hitbox.x = n_x;
        hitbox.y = n_y;
    }

    public void draw(SpriteBatch spriteBatch) {
        spriteBatch.draw(texture, getCentreX(), getCentreY(), texture.getWidth(), texture.getHeight());
    }
    public void drawHitbox(ShapeRenderer shapeRenderer) {
        shapeRenderer.circle(getX(), getY(), hitbox_rad);
    }


    public void changeRadius(int rad) {
        hitbox_rad = rad;
        ((Circle) hitbox).setRadius(rad);
    }

    public float getX() {
        return x;
    }
    public float getY() {
        return y;
    }
    public float getCentreX(){
        return hitbox.x;
    }
    public float getCentreY() {
        return hitbox.y;
    }
}
