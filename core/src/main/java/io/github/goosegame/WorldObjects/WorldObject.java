package io.github.goosegame.WorldObjects;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;
import io.github.goosegame.Animation.AnimationManager;
import io.github.goosegame.Animation.Animator;
import io.github.goosegame.Entities.Entity;

public abstract class WorldObject implements Disposable {

    private float hitbox_radius;
    private final boolean isCollidable;
    private final float SCALE;

    protected AnimationManager animationManager = new AnimationManager();
    protected TextureRegion drawnTexture;
    public Circle hitbox;


    public WorldObject(float n_x, float n_y, float radius, float scale, boolean n_isCollidable) {
        hitbox_radius = radius;
        SCALE = scale;
        hitbox_radius *= SCALE;
        hitbox = new Circle(n_x, n_y, hitbox_radius);

        isCollidable = n_isCollidable;
    }

    public abstract void update(float delta);


    public boolean isCollidable() {
        return isCollidable;
    }

    public void changePos(float n_x, float n_y) {
        hitbox.x = n_x;
        hitbox.y = n_y;
    }

    public void draw(SpriteBatch spriteBatch) {
        if (drawnTexture != null) spriteBatch.draw(drawnTexture, getX(), getY(), getWidth(), getHeight());
    }
    public void drawHitbox(ShapeRenderer shapeRenderer) {
        shapeRenderer.circle(getCentreX(), getCentreY(), hitbox_radius, 12);
    }


    public void changeRadius(int rad) {
        hitbox_radius = rad;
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

    public float getHitbox_radius() {return hitbox_radius;}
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
    public void setCentreX(float n_x) {hitbox.x = n_x;}
    public void setCentreY(float n_y) {hitbox.y = n_y;}
    public void setDrawnTexture(TextureRegion new_texture) {
        drawnTexture = new_texture;
    }
    public void addAnimationTexture(Texture spriteSheet, int rows, int cols, int fps, String tag) {animationManager.add(new Animator(spriteSheet, rows, cols, fps, tag));}

    public float getWidth(){
        if (drawnTexture != null)
            return drawnTexture.getRegionWidth()*SCALE;
        return hitbox_radius*2;}
    public float getHeight() {
        if (drawnTexture != null)
            return drawnTexture.getRegionHeight()*SCALE;
        return hitbox_radius*2;}

    @Override
    public void dispose() {
        if (this.drawnTexture != null) {
            drawnTexture.getTexture().dispose();
        }
        for(Animator animator : animationManager.getAnimations()){
            if (animator.getCurrentTexture() != null) {
                animator.getCurrentTexture().getTexture().dispose();
            }
        }
    }

}
