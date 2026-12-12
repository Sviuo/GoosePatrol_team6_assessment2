package io.github.goosegame.WorldObjects;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;
import io.github.goosegame.Entities.Entity;

public abstract class WorldObject implements Disposable {

    private float hitbox_rad;
    private final boolean isCollidable;
    private final float SCALE;

    protected TextureRegion texture;
    public Circle hitbox;


    public WorldObject(float n_x, float n_y, float radius, float scale, boolean n_isCollidable) {
        hitbox_rad = radius;
        SCALE = scale;
        hitbox_rad *= SCALE;
        hitbox = new Circle(n_x, n_y, hitbox_rad);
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
        if (texture != null) spriteBatch.draw(texture, getX(), getY(), getWidth(), getHeight());
    }
    public void drawHitbox(ShapeRenderer shapeRenderer) {
        shapeRenderer.circle(getCentreX(), getCentreY(), hitbox_rad, 12);
    }


    public void changeRadius(int rad) {
        hitbox_rad = rad;
        hitbox.setRadius(rad);
    }

    public boolean overlaps(Object other) {
        if (other instanceof WorldObject && other != this) {
            return ((WorldObject) other).hitbox.overlaps(this.hitbox);
        }
        if (other instanceof Entity){
            return ((Entity) other).hitbox.overlaps(this.hitbox);
        }
        else {
            return false;
        }
    }

    public float getHitbox_radius() {return hitbox_rad;}
    public float getX() {
        return hitbox.x - getWidth()/2f;
    }
    public float getY() {
        return hitbox.y - getHeight()/2f;
    }
    public float getCentreX(){
        return hitbox.x;
    }
    public float getCentreY() {
        return hitbox.y;
    }
    public float getWidth() {
        return texture.getTexture().getWidth() * SCALE;
    }
    public float getHeight() {
        return texture.getTexture().getHeight() * SCALE;
    }
    public void setCentreX(float n_x) {hitbox.x = n_x;}
    public void setCentreY(float n_y) {hitbox.y = n_y;}
    public void setTexture(TextureRegion new_texture) {
        texture = new_texture;
    }

}
