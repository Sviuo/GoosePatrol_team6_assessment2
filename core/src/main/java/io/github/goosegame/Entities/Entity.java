package io.github.goosegame.Entities;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import io.github.goosegame.Screens.GameScreen;
import io.github.goosegame.WorldObjects.WorldObject;

public abstract class Entity implements Disposable {
    protected final Player player;
    protected final Array<Goose> geese;
    protected final Array<WorldObject> worldObjects;

    protected final Vector2 velocity = new Vector2(0, 0);    // velocity of entity
    public final Circle hitbox;                                    // entity hitbox
    protected TextureRegion texture;                               // texture of entity
    protected float hitbox_radius;                                 // scaled hitbox

    protected final float SCALE;                                   // scale of entity - scales texture and radius
    protected final float BASE_RADIUS;                             // base radius - is scaled by the constructor

    public Entity(float startX, float startY, float radius, float scale, Player player, Array<Goose> geese, Array<WorldObject> worldObjects) {
        this.player = player;
        this.geese = geese;
        this.worldObjects = worldObjects;

        this.SCALE = scale;
        BASE_RADIUS = radius;

        hitbox_radius = BASE_RADIUS * SCALE;

        hitbox = new Circle(startX, startY, hitbox_radius);
        hitbox.setPosition(startX, startY);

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

    // --- Abstract methods --- //
    public abstract void update(float delta);

    // --- Getters and Setters --- //
    public float getCentreY() {
        return hitbox.y;
    }
    public float getCentreX() {
        return hitbox.x;
    }
    public float getHitbox_radius() {return hitbox_radius;}
    public void setCentreX(float n_x) {hitbox.x = n_x;}
    public void setCentreY(float n_y) {hitbox.y = n_y;}
    public void setTexture(TextureRegion new_texture) { texture = new_texture;}


    // getters that use textures MAY have to deal with a null texture -
    // 2nd return statement just precaution as they should be almost equivalent
    public float getWidth(){
        if (texture != null)
            return texture.getRegionWidth()*SCALE;
        return hitbox_radius*2;}
    public float getHeight() {
        if (texture != null)
            return texture.getRegionHeight()*SCALE;
        return hitbox_radius*2;}
    public float getX() {
        if (texture != null)
            return hitbox.x - (texture.getRegionWidth()*SCALE)/2f;
        return hitbox.x - hitbox_radius;
    }
    public float getY() {
        if (texture != null)
            return hitbox.y - (texture.getRegionHeight()*SCALE)/2f;
        return hitbox.y - hitbox_radius;
    }
}
