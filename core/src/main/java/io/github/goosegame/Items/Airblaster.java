package io.github.goosegame.Items;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import io.github.goosegame.Entities.Goose;
import io.github.goosegame.Entities.Player;
import io.github.goosegame.Util.Body;
import io.github.goosegame.Util.ObjectTable;
import io.github.goosegame.WorldObjects.Collider;

/**
 * Shoots an air projectile at geese to disperse them
 */
public class Airblaster extends Item{

    private final TextureRegion airblasterTexture;
    private final TextureRegion airProjectileTexture;

    private OrthographicCamera camera;                     // camera associated with world
    private final Vector3 mouseWorld = new Vector3();      // position vector for mouse on screen

    private final Collider projectile;                     // gives projectile collision + methods from Body class
    private final float projectileRadius = 15;             // projectile hitbox radius
    private final float SPEED = 200f;                      // speed of projectile
    private final Vector2 velocity;                        // projectile velocity
    private float rotation;                                // rotation of the airblaster so that the air projectile faces the correct direction
    private static final float DURATION = 3f;              // time that the projectile lasts for

    private final Array<Goose> scared;                     // array of geese just scared by projectile
    private final ObjectTable objectTable;                 // local reference to objectTable
    private final Array<Body> nearby;                      // bodies near to the projectile

    private final float MULTI = 0.1f;                      // multiplier for each goose scared. Makes getting more geese in 1 go beneficial to score.
    private final int SCORE_PER_GOOSE = 15;                // score rewarded for each goose scared with projectile
    private static final int MAX_AMOUNT = 5;               // Max amount the player can hold of this item
    private static final float COOLDOWN = 5f;              // time between uses
    private static final float PICKUP_RADIUS = 30f;        // range of pickup hitbox
    private static final float SCALE = 0.7f;               // Scale - scales texture

    public Airblaster(float n_x, float n_y, Player player, Inventory inventory, ObjectTable objectTable, TextureRegion airblasterTexture, TextureRegion airProjectileTexture) {
        super("Air Blaster", DURATION, true, MAX_AMOUNT, n_x, n_y, PICKUP_RADIUS, COOLDOWN, SCALE, player, inventory);

        this.objectTable = objectTable;
        this.airblasterTexture = airblasterTexture;
        this.airProjectileTexture = airProjectileTexture;

        scared = new Array<>();
        nearby = new Array<>();
        velocity = new Vector2(0, 0);
        projectile = new Collider(0, 0, projectileRadius);

        setTexture(airblasterTexture);
        setPlacedTexture(airProjectileTexture);
    }

    @Override
    public void update(float delta) {
       super.update(delta);

       if (justFinished) velocity.set(0, 0);

       // If projectile being fired
       if (onFloor && timeLeft > 0) {
           placedX += SPEED * delta * velocity.x;
           placedY += SPEED * delta * velocity.y;

           projectile.setHitboxCentreX(placedX);
           projectile.setHitboxCentreY(placedY);

           objectTable.getNearby(projectile, nearby);
           for (int i = 0; i < nearby.size; ++i) {
               Body body = nearby.get(i);
               if (body instanceof Goose goose) {
                   if (projectile.overlaps(goose) && !goose.isScared()) {
                       scared.add(goose);
                       goose.scare(10f); // arbitrary long time to just send goose off-screen
                   }
               }
           }
       }
    }

    @Override
    public void useItem() {
        super.useItem();
        mouseWorld.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
        if (camera != null) {
            camera.unproject(mouseWorld);
            velocity.set(mouseWorld.x - player.getCentreX(), mouseWorld.y - player.getCentreY());
        } else {
            velocity.set(
                Gdx.input.getX() - Gdx.graphics.getWidth() / 2f,
                Gdx.graphics.getHeight() / 2f - Gdx.input.getY()
            );
        }

        scared.clear();
        if (!velocity.isZero(0.0001f)) velocity.nor();
        rotation = velocity.angleDeg();
    }

    @Override
    public void drawItem(SpriteBatch spriteBatch) {
        // If a placedTexture is given it is used, otherwise fallback onto default icon texture
        TextureRegion drawn = placedTexture != null ? placedTexture : texture;
        if (onFloor && drawn != null) {
            spriteBatch.draw(drawn, placedX - (size / 2f), placedY - (size / 2f),
                size/2f, size/2f,  size, size, 1f, 1f,
                rotation);
        }
    }

    @Override
    public int getScore() {
        int score = 0;
        float currentMultiplier = 1.0f;
        for (int i = 0; i < scared.size; ++i) {
            score += (int)(SCORE_PER_GOOSE * currentMultiplier);
            currentMultiplier += MULTI;
        }
        return score;
    }

    @Override
    public void drawPlacedEffect(ShapeRenderer shapeRenderer, float delta) {

    }

    @Override
    public Item copy() {
        return null;
    }


    public void setCamera(OrthographicCamera camera) {
        this.camera = camera;
    }

}
